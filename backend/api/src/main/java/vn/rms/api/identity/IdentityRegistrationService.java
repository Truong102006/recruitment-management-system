package vn.rms.api.identity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class IdentityRegistrationService {
    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;
    private final PasswordEncoder passwordEncoder;
    private final AuthMailOutboxWriter authMailOutboxWriter;
    private final ConcurrentHashMap<String, AttemptWindow> rateLimits = new ConcurrentHashMap<>();

    public IdentityRegistrationService(JdbcTemplate jdbcTemplate, TransactionTemplate transactionTemplate,
            PasswordEncoder passwordEncoder, AuthMailOutboxWriter authMailOutboxWriter) {
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = transactionTemplate;
        this.passwordEncoder = passwordEncoder;
        this.authMailOutboxWriter = authMailOutboxWriter;
    }

    public RegistrationOutcome register(RegisterRequest request, String ipAddress) {
        String email = IdentityInputRules.email(request.email());
        IdentityInputRules.password(request.password());
        String fullName = IdentityInputRules.fullName(request.fullName());
        List<String> roles = new ArrayList<>(List.of("CANDIDATE"));
        if (request.role() != null) {
            if (!request.role().equals("CANDIDATE") && !request.role().equals("RECRUITER")) {
                throw new vn.rms.core.identity.IdentityAuthException(
                        400, "VALIDATION_FAILED", "role must be CANDIDATE or RECRUITER");
            }
            if (request.role().equals("RECRUITER")) {
                roles.add("RECRUITER");
            }
        }
        checkRateLimit("register:" + ipAddress, 10, 60_000);
        String passwordHash = passwordEncoder.encode(request.password());
        try {
            RegisterResponse response = transactionTemplate.execute(status -> {
                List<UUID> existing = jdbcTemplate.query(
                        "SELECT id FROM user_account WHERE email = ? FOR UPDATE",
                        (rs, row) -> rs.getObject("id", UUID.class), email);
                if (!existing.isEmpty()) {
                    return null;
                }
                UUID userId = UUID.randomUUID();
                Instant now = Instant.now();
                jdbcTemplate.update("INSERT INTO user_account (id, email, password_hash, full_name, status, version) "
                                + "VALUES (?, ?, ?, ?, 'ACTIVE', 0)",
                        userId, email, passwordHash, fullName);
                for (String role : roles) {
                    jdbcTemplate.update("INSERT INTO user_role (user_id, role) VALUES (?, ?)", userId, role);
                }
                jdbcTemplate.update("INSERT INTO candidate_profile (user_id, updated_at, version) "
                        + "VALUES (?, ?, 0) ON CONFLICT (user_id) DO NOTHING", userId,
                        java.sql.Timestamp.from(now));
                authMailOutboxWriter.createTokenAndEvent(userId, email, "VERIFY_EMAIL",
                        "auth.verification_requested", 24 * 60 * 60 * 1000L, now, 0);
                return new RegisterResponse(userId.toString(), email, fullName, roles, "ACTIVE", true);
            });
            return response == null ? RegistrationOutcome.alreadyRegistered() : RegistrationOutcome.created(response);
        } catch (DuplicateKeyException duplicate) {
            return RegistrationOutcome.alreadyRegistered();
        }
    }

    private void checkRateLimit(String key, int limit, long windowMillis) {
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
            throw new vn.rms.core.identity.IdentityAuthException(
                    429, "TOO_MANY_REQUESTS", "Too many registration attempts");
        }
    }

    public record RegistrationOutcome(boolean duplicate, RegisterResponse response) {
        static RegistrationOutcome alreadyRegistered() {
            return new RegistrationOutcome(true, null);
        }

        static RegistrationOutcome created(RegisterResponse response) {
            return new RegistrationOutcome(false, response);
        }
    }

    private record AttemptWindow(long startedAt, int count) {
    }
}
