package vn.rms.api.identity;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.identity.SessionTokenRules;

@Service
public class AuthMailOutboxWriter {
    private final JdbcTemplate jdbcTemplate;
    private final TokenEncryptionService tokenEncryptionService;
    private final ObjectMapper objectMapper;

    public AuthMailOutboxWriter(JdbcTemplate jdbcTemplate, TokenEncryptionService tokenEncryptionService,
            ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.tokenEncryptionService = tokenEncryptionService;
        this.objectMapper = objectMapper;
    }

    public UUID createTokenAndEvent(UUID userId, String email, String purpose, String eventType,
            long ttlMillis, Instant now, int aggregateVersion) {
        UUID tokenId = UUID.randomUUID();
        UUID eventId = UUID.randomUUID();
        String rawToken = SessionTokenRules.newToken();
        Instant expiresAt = now.plusMillis(ttlMillis);
        jdbcTemplate.update("INSERT INTO auth_token (id, user_id, purpose, token_hash, expires_at) "
                        + "VALUES (?, ?, ?, ?, ?)",
                tokenId, userId, purpose, SessionTokenRules.sha256(rawToken), Timestamp.from(expiresAt));
        EncryptedTokenEnvelope envelope = tokenEncryptionService.encrypt(rawToken, tokenId.toString(),
                userId.toString(), purpose, eventId.toString());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("userId", userId.toString());
        payload.put("email", email);
        payload.put("tokenId", tokenId.toString());
        payload.put("expiresAt", expiresAt.toString());
        try {
            payload.put("encryptedEnvelope", objectMapper.writeValueAsString(envelope));
            jdbcTemplate.update("INSERT INTO outbox_event "
                            + "(id, aggregate_type, aggregate_id, event_type, payload, schema_version, "
                            + "aggregate_version, created_at) VALUES (?, 'AUTH', ?, ?, ?::jsonb, 1, ?, ?)",
                    eventId, userId, eventType, objectMapper.writeValueAsString(payload),
                    aggregateVersion, Timestamp.from(now));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize auth mail event", exception);
        }
        return tokenId;
    }
}
