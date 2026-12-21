package vn.rms.api.identity;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionTokenRules;

@Service
public class AuthTokenWorkflowService {
    private static final long VERIFY_TTL_MILLIS = 24 * 60 * 60 * 1000L;
    private static final long RESET_TTL_MILLIS = 30 * 60 * 1000L;

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;
    private final PasswordEncoder passwordEncoder;
    private final AuthMailOutboxWriter authMailOutboxWriter;
    private final ConcurrentHashMap<String, AttemptWindow> rateLimits = new ConcurrentHashMap<>();

    public AuthTokenWorkflowService(JdbcTemplate jdbcTemplate, TransactionTemplate transactionTemplate,
            PasswordEncoder passwordEncoder, AuthMailOutboxWriter authMailOutboxWriter) {
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = transactionTemplate;
        this.passwordEncoder = passwordEncoder;
        this.authMailOutboxWriter = authMailOutboxWriter;
    }

    public void verifyEmail(String rawToken) {
        if (rawToken == null || rawToken.isEmpty()) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Token is required");
        }
        TokenOwner token = findToken(rawToken, "VERIFY_EMAIL");
        if (token == null) {
            throw tokenInvalid();
        }
        transactionTemplate.execute(status -> {
            AccountRow account = lockAccount(token.userId());
            if (account == null || !"ACTIVE".equals(account.status())) {
                throw new IdentityAuthException(409, "ACCOUNT_LOCKED_OR_UNAVAILABLE",
                        "Account is locked or unavailable");
            }
            consumeToken(token.id());
            jdbcTemplate.update("UPDATE user_account SET email_verified_at = ?, version = version + 1 "
                            + "WHERE id = ? AND email_verified_at IS NULL",
                    Timestamp.from(Instant.now()), token.userId());
            return null;
        });
    }

    public void resendVerification(String emailValue, String ipAddress) {
        String email = IdentityInputRules.email(emailValue);
        checkRateLimit("resend:" + ipAddress + ":" + email, 3, 60_000, "Too many verification requests");
        issueTokenIfAccountIsActive(email, "VERIFY_EMAIL", "auth.verification_requested", VERIFY_TTL_MILLIS);
    }

    public void forgotPassword(String emailValue, String ipAddress) {
        String email = IdentityInputRules.email(emailValue);
        checkRateLimit("forgot:" + ipAddress + ":" + email, 3, 60_000, "Too many password reset requests");
        issueTokenIfAccountIsActive(email, "RESET_PASSWORD", "auth.password_reset_requested", RESET_TTL_MILLIS);
    }

    public void resetPassword(String rawToken, String newPassword) {
        if (rawToken == null || rawToken.isEmpty()) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Token is required");
        }
        IdentityInputRules.password(newPassword);
        String encodedPassword = passwordEncoder.encode(newPassword);
        TokenOwner token = findToken(rawToken, "RESET_PASSWORD");
        if (token == null) {
            throw tokenInvalid();
        }
        Instant now = Instant.now();
        transactionTemplate.execute(status -> {
            AccountRow account = lockAccount(token.userId());
            if (account == null || !"ACTIVE".equals(account.status())) {
                throw new IdentityAuthException(409, "ACCOUNT_LOCKED_OR_UNAVAILABLE",
                        "Account is locked or unavailable");
            }
            consumeToken(token.id());
            jdbcTemplate.update("UPDATE user_account SET password_hash = ?, version = version + 1 WHERE id = ?",
                    encodedPassword, token.userId());
            jdbcTemplate.update("UPDATE auth_session SET revoked_at = ?, updated_at = ? "
                            + "WHERE user_id = ? AND revoked_at IS NULL",
                    Timestamp.from(now), Timestamp.from(now), token.userId());
            invalidateActiveTokens(token.userId(), "RESET_PASSWORD", now);
            return null;
        });
    }

    private void issueTokenIfAccountIsActive(String email, String purpose, String eventType, long ttlMillis) {
        transactionTemplate.execute(status -> {
            List<AccountRow> accounts = jdbcTemplate.query(
                    "SELECT id, email, status, version FROM user_account WHERE email = ? FOR UPDATE",
                    (rs, row) -> new AccountRow(rs.getObject("id", UUID.class), rs.getString("email"),
                            rs.getString("status"), rs.getInt("version")), email);
            if (accounts.isEmpty() || !"ACTIVE".equals(accounts.getFirst().status())) {
                return null;
            }
            AccountRow account = accounts.getFirst();
            Instant now = Instant.now();
            invalidateActiveTokens(account.id(), purpose, now);
            authMailOutboxWriter.createTokenAndEvent(
                    account.id(), account.email(), purpose, eventType, ttlMillis, now, account.version());
            return null;
        });
    }

    private TokenOwner findToken(String rawToken, String purpose) {
        List<TokenOwner> tokens = jdbcTemplate.query(
                "SELECT id, user_id FROM auth_token WHERE token_hash = ? AND purpose = ?",
                (rs, row) -> new TokenOwner(rs.getObject("id", UUID.class), rs.getObject("user_id", UUID.class)),
                SessionTokenRules.sha256(rawToken), purpose);
        return tokens.isEmpty() ? null : tokens.getFirst();
    }

    private AccountRow lockAccount(UUID userId) {
        List<AccountRow> accounts = jdbcTemplate.query(
                "SELECT id, email, status, version FROM user_account WHERE id = ? FOR UPDATE",
                (rs, row) -> new AccountRow(rs.getObject("id", UUID.class), rs.getString("email"),
                        rs.getString("status"), rs.getInt("version")), userId);
        return accounts.isEmpty() ? null : accounts.getFirst();
    }

    private void consumeToken(UUID tokenId) {
        int updated = jdbcTemplate.update("UPDATE auth_token SET consumed_at = ? WHERE id = ? "
                        + "AND consumed_at IS NULL AND invalidated_at IS NULL AND expires_at > clock_timestamp()",
                Timestamp.from(Instant.now()), tokenId);
        if (updated != 1) {
            throw tokenInvalid();
        }
    }

    private void invalidateActiveTokens(UUID userId, String purpose, Instant now) {
        jdbcTemplate.update("UPDATE auth_token SET invalidated_at = ? WHERE user_id = ? AND purpose = ? "
                + "AND consumed_at IS NULL AND invalidated_at IS NULL", Timestamp.from(now), userId, purpose);
    }

    private void checkRateLimit(String key, int limit, long windowMillis, String message) {
        long now = System.currentTimeMillis();
        AtomicBoolean allowed = new AtomicBoolean(true);
        rateLimits.compute(key, (ignored, window) -> {
            if (window == null || now - window.startedAt() >= windowMillis) {
                return new AttemptWindow(now, 1);
            }
            if (window.count() >= limit) {
                allowed.set(false);
                return window;
            }
            return new AttemptWindow(window.startedAt(), window.count() + 1);
        });
        if (!allowed.get()) {
            throw new IdentityAuthException(429, "TOO_MANY_REQUESTS", message);
        }
    }

    private IdentityAuthException tokenInvalid() {
        return new IdentityAuthException(409, "TOKEN_INVALID_OR_EXPIRED", "Token is invalid or expired");
    }

    private record TokenOwner(UUID id, UUID userId) {
    }

    private record AccountRow(UUID id, String email, String status, int version) {
    }

    private record AttemptWindow(long startedAt, int count) {
    }
}
