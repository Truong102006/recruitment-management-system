package vn.rms.worker;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Repository
public class JdbcWorkerRepository {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public JdbcWorkerRepository(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    public OutboxClaim claimOutbox(int limit, Duration leaseDuration) {
        UUID leaseToken = UUID.randomUUID();
        List<OutboxEventRecord> events = jdbcTemplate.query("""
                WITH selected AS (
                    SELECT id
                    FROM outbox_event
                    WHERE status IN ('PENDING', 'PROCESSING')
                      AND (locked_until IS NULL OR locked_until < now())
                      AND next_retry_at <= now()
                    ORDER BY created_at ASC
                    LIMIT ?
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE outbox_event AS target
                SET status = 'PROCESSING',
                    attempt_count = target.attempt_count + 1,
                    locked_until = now() + (? * interval '1 millisecond'),
                    lease_token = ?
                FROM selected
                WHERE target.id = selected.id
                RETURNING target.id, target.aggregate_type, target.aggregate_id,
                          target.event_type, target.payload::text AS payload,
                          target.attempt_count, target.created_at
                """, (rs, rowNum) -> mapOutboxEvent(rs), limit, leaseDuration.toMillis(), leaseToken);
        return new OutboxClaim(leaseToken, events);
    }

    public int renewOutboxLease(UUID leaseToken, Duration leaseDuration) {
        return jdbcTemplate.update("""
                UPDATE outbox_event
                SET locked_until = now() + (? * interval '1 millisecond')
                WHERE lease_token = ? AND status = 'PROCESSING'
                """, leaseDuration.toMillis(), leaseToken);
    }

    public boolean lockOutboxEvent(OutboxEventRecord event, UUID leaseToken) {
        List<UUID> rows = jdbcTemplate.query("""
                SELECT id
                FROM outbox_event
                WHERE id = ? AND status = 'PROCESSING'
                  AND lease_token = ? AND locked_until > now()
                FOR UPDATE
                """, (rs, rowNum) -> rs.getObject("id", UUID.class), event.id(), leaseToken);
        return !rows.isEmpty();
    }

    public boolean markOutboxDone(UUID eventId, UUID leaseToken) {
        return jdbcTemplate.update("""
                UPDATE outbox_event
                SET status = 'DONE', locked_until = NULL, lease_token = NULL, processed_at = now()
                WHERE id = ? AND status = 'PROCESSING' AND lease_token = ? AND locked_until > now()
                """, eventId, leaseToken) == 1;
    }

    public boolean retryOutbox(UUID eventId, UUID leaseToken, Instant nextRetryAt, String errorCode) {
        return jdbcTemplate.update("""
                UPDATE outbox_event
                SET status = 'PENDING', locked_until = NULL, lease_token = NULL,
                    next_retry_at = ?, last_error_code = ?
                WHERE id = ? AND status = 'PROCESSING' AND lease_token = ? AND locked_until > now()
                """, Timestamp.from(nextRetryAt), errorCode, eventId, leaseToken) == 1;
    }

    public boolean failOutbox(UUID eventId, UUID leaseToken, String errorCode) {
        return jdbcTemplate.update("""
                UPDATE outbox_event
                SET status = 'FAILED', locked_until = NULL, lease_token = NULL, last_error_code = ?
                WHERE id = ? AND status = 'PROCESSING' AND lease_token = ? AND locked_until > now()
                """, errorCode, eventId, leaseToken) == 1;
    }

    public EmailClaim claimEmailDeliveries(int limit, Duration leaseDuration) {
        UUID leaseToken = UUID.randomUUID();
        List<EmailDeliveryRecord> deliveries = jdbcTemplate.query("""
                WITH selected AS (
                    SELECT id
                    FROM email_delivery
                    WHERE status IN ('PENDING', 'SENDING')
                      AND (locked_until IS NULL OR locked_until < now())
                      AND next_retry_at <= now()
                    ORDER BY created_at ASC
                    LIMIT ?
                    FOR UPDATE SKIP LOCKED
                )
                UPDATE email_delivery AS target
                SET status = 'SENDING',
                    attempt_count = target.attempt_count + 1,
                    locked_until = now() + (? * interval '1 millisecond'),
                    lease_token = ?
                FROM selected
                WHERE target.id = selected.id
                RETURNING target.id, target.event_id, target.user_id, target.template_code,
                          target.recipient_email, target.attempt_count
                """, (rs, rowNum) -> new EmailDeliveryRecord(
                rs.getObject("id", UUID.class),
                rs.getObject("event_id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getString("template_code"),
                rs.getString("recipient_email"),
                rs.getInt("attempt_count")), limit, leaseDuration.toMillis(), leaseToken);
        return new EmailClaim(leaseToken, deliveries);
    }

    public int renewEmailLease(UUID leaseToken, Duration leaseDuration) {
        return jdbcTemplate.update("""
                UPDATE email_delivery
                SET locked_until = now() + (? * interval '1 millisecond')
                WHERE lease_token = ? AND status = 'SENDING'
                """, leaseDuration.toMillis(), leaseToken);
    }

    public boolean markEmailSent(UUID deliveryId, UUID leaseToken, String providerMessageId) {
        return jdbcTemplate.update("""
                UPDATE email_delivery
                SET status = 'SENT', sent_at = now(), locked_until = NULL, lease_token = NULL,
                    provider_message_id = ?
                WHERE id = ? AND status = 'SENDING' AND lease_token = ? AND locked_until > now()
                """, providerMessageId, deliveryId, leaseToken) == 1;
    }

    public boolean retryEmail(UUID deliveryId, UUID leaseToken, Instant nextRetryAt, String errorCode) {
        return jdbcTemplate.update("""
                UPDATE email_delivery
                SET status = 'PENDING', locked_until = NULL, lease_token = NULL,
                    next_retry_at = ?, last_error_code = ?
                WHERE id = ? AND status = 'SENDING' AND lease_token = ? AND locked_until > now()
                """, Timestamp.from(nextRetryAt), errorCode, deliveryId, leaseToken) == 1;
    }

    public boolean failEmail(UUID deliveryId, UUID leaseToken, String errorCode) {
        return jdbcTemplate.update("""
                UPDATE email_delivery
                SET status = 'FAILED', locked_until = NULL, lease_token = NULL, last_error_code = ?
                WHERE id = ? AND status = 'SENDING' AND lease_token = ? AND locked_until > now()
                """, errorCode, deliveryId, leaseToken) == 1;
    }

    private OutboxEventRecord mapOutboxEvent(ResultSet rs) throws SQLException {
        try {
            JsonNode payload = objectMapper.readTree(rs.getString("payload"));
            return new OutboxEventRecord(
                    rs.getObject("id", UUID.class),
                    rs.getString("aggregate_type"),
                    rs.getObject("aggregate_id", UUID.class),
                    rs.getString("event_type"),
                    payload,
                    rs.getInt("attempt_count"),
                    rs.getTimestamp("created_at").toInstant());
        } catch (Exception exception) {
            throw new SQLException("Could not parse outbox payload", exception);
        }
    }
}
