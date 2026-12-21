package vn.rms.worker;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpireProposalsJob {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactions;
    private final WorkerProperties properties;

    public ExpireProposalsJob(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper,
            TransactionTemplate transactions, WorkerProperties properties) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.transactions = transactions;
        this.properties = properties;
    }

    public int runOnce() {
        Integer expiredCount = transactions.execute(status -> {
            List<ExpiredInterview> expired = jdbcTemplate.query("""
                    WITH selected AS (
                        SELECT id
                        FROM interview
                        WHERE status = 'PROPOSED' AND expires_at <= now()
                        ORDER BY expires_at ASC
                        LIMIT ?
                        FOR UPDATE SKIP LOCKED
                    )
                    UPDATE interview AS target
                    SET status = 'EXPIRED'
                    FROM selected
                    WHERE target.id = selected.id
                    RETURNING target.id, target.application_id, target.version
                    """, (rs, rowNum) -> new ExpiredInterview(
                    rs.getObject("id", UUID.class),
                    rs.getObject("application_id", UUID.class),
                    rs.getInt("version")), properties.getOutboxBatchSize());
            for (ExpiredInterview interview : expired) {
                try {
                    String payload = objectMapper.writeValueAsString(java.util.Map.of(
                            "interviewId", interview.interviewId().toString(),
                            "applicationId", interview.applicationId().toString()));
                    jdbcTemplate.update("""
                            INSERT INTO outbox_event
                                (id, aggregate_type, aggregate_id, event_type, payload, status, attempt_count,
                                 next_retry_at, schema_version, aggregate_version, created_at)
                            VALUES (?, 'INTERVIEW', ?, 'interview.expired', ?::jsonb, 'PENDING', 0,
                                    now(), 1, ?, now())
                            """, UUID.randomUUID(), interview.interviewId(), payload, interview.version());
                } catch (Exception exception) {
                    throw new IllegalStateException("Could not append interview expiry event", exception);
                }
            }
            return expired.size();
        });
        return expiredCount == null ? 0 : expiredCount;
    }

    private record ExpiredInterview(UUID interviewId, UUID applicationId, int version) {
    }
}
