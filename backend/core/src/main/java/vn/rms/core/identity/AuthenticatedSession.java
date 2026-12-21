package vn.rms.core.identity;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record AuthenticatedSession(
        UUID sessionId,
        UUID userId,
        String email,
        String fullName,
        String status,
        List<String> roles,
        Instant expiresAt,
        Instant lastSeenAt,
        Instant revokedAt) {
}
