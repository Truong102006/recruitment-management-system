package vn.rms.api.identity;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import vn.rms.core.identity.AuthenticatedSession;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.IdentityRepository;
import vn.rms.core.identity.LoginResult;
import vn.rms.core.identity.SessionAuthContext;
import vn.rms.core.identity.SessionTokenRules;
import vn.rms.core.identity.SessionView;
import vn.rms.core.identity.UserAuthRecord;

@Service
public class IdentityAuthenticationService {
    private static final String DUMMY_BCRYPT_HASH =
            "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

    private final IdentityRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String csrfSecret;
    private final ConcurrentHashMap<String, AttemptWindow> rateLimits = new ConcurrentHashMap<>();

    public IdentityAuthenticationService(
            IdentityRepository repository,
            PasswordEncoder passwordEncoder,
            @Value("${CSRF_SECRET:default_csrf_secret_key_32_bytes_long_12345}") String csrfSecret) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.csrfSecret = csrfSecret;
    }

    public LoginResult login(String email, String password, String ipAddress) {
        String normalizedEmail = normalizeEmail(email);
        if (password == null || password.isEmpty()) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Password is required");
        }
        checkRateLimit("login:" + ipAddress + ":" + normalizedEmail, 5, 60_000);

        UserAuthRecord initialUser = repository.findUserByEmail(normalizedEmail).orElse(null);
        String hashToCheck = initialUser == null ? DUMMY_BCRYPT_HASH : initialUser.passwordHash();
        boolean passwordValid;
        try {
            passwordValid = passwordEncoder.matches(password, hashToCheck);
        } catch (IllegalArgumentException invalidPassword) {
            passwordValid = false;
        }
        if (initialUser == null || !passwordValid) {
            throw new IdentityAuthException(401, "UNAUTHORIZED", "Invalid email or password");
        }

        String token = SessionTokenRules.newToken();
        java.util.UUID sessionId = java.util.UUID.randomUUID();
        String csrfToken = SessionTokenRules.csrfToken(sessionId.toString(), csrfSecret);
        Instant now = Instant.now();
        UserAuthRecord lockedUser = repository.createSessionIfPasswordUnchanged(
                initialUser,
                sessionId,
                SessionTokenRules.sha256(token),
                SessionTokenRules.sha256(csrfToken),
                now.plusMillis(SessionTokenRules.ABSOLUTE_TTL_MILLIS),
                now);
        return new LoginResult(lockedUser, token, csrfToken);
    }

    public Optional<SessionAuthContext> validateSessionToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return Optional.empty();
        }
        Optional<AuthenticatedSession> sessionResult =
                repository.findSessionByTokenHash(SessionTokenRules.sha256(rawToken));
        if (sessionResult.isEmpty()) {
            return Optional.empty();
        }
        AuthenticatedSession session = sessionResult.get();
        Instant now = Instant.now();
        if (session.revokedAt() != null
                || !now.isBefore(session.expiresAt())
                || now.toEpochMilli() - session.lastSeenAt().toEpochMilli() > SessionTokenRules.IDLE_TTL_MILLIS
                || !"ACTIVE".equals(session.status())) {
            return Optional.empty();
        }
        if (now.toEpochMilli() - session.lastSeenAt().toEpochMilli() > 60_000) {
            try {
                repository.updateLastSeen(session.sessionId(), now);
            } catch (RuntimeException ignored) {
                // A failed activity timestamp update does not revoke a valid session.
            }
        }
        String csrfToken = SessionTokenRules.csrfToken(session.sessionId().toString(), csrfSecret);
        return Optional.of(new SessionAuthContext(session, csrfToken));
    }

    public SessionView getSession(String rawToken) {
        SessionAuthContext context = validateSessionToken(rawToken)
                .orElseThrow(() -> new IdentityAuthException(
                        401, "UNAUTHORIZED", "Session is invalid or expired"));
        AuthenticatedSession session = context.session();
        return new SessionView(session.userId().toString(), session.email(), session.fullName(),
                session.roles(), session.status(), context.csrfToken());
    }

    public void logout(String rawToken) {
        if (rawToken != null && !rawToken.isBlank()) {
            repository.revokeSessionByTokenHash(SessionTokenRules.sha256(rawToken), Instant.now());
        }
    }

    public boolean isCsrfTokenValid(String providedToken, SessionAuthContext session) {
        return SessionTokenRules.constantTimeEquals(providedToken, session.csrfToken());
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Email is invalid");
        }
        String normalized = email.trim().toLowerCase(java.util.Locale.ROOT);
        if (!normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Email is invalid");
        }
        return normalized;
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
            throw new IdentityAuthException(429, "TOO_MANY_REQUESTS", "Too many login attempts");
        }
    }

    private record AttemptWindow(long startedAt, int count) {
    }
}
