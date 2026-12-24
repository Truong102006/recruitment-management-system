package vn.rms.core.identity;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface IdentityRepository {
    Optional<UserAuthRecord> findUserByEmail(String normalizedEmail);

    UserAuthRecord createSessionIfPasswordUnchanged(
            UserAuthRecord initialUser,
            UUID sessionId,
            String tokenHash,
            String csrfHash,
            Instant expiresAt,
            Instant now);

    Optional<AuthenticatedSession> findSessionByTokenHash(String tokenHash);

    void updateLastSeen(UUID sessionId, Instant lastSeenAt);

    void revokeSessionByTokenHash(String tokenHash, Instant revokedAt);
}
