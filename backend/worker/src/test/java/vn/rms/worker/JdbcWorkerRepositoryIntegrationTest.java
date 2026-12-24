package vn.rms.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest(classes = WorkerConfiguration.class, properties = {
        "rms.worker.enabled=false",
        "spring.flyway.enabled=false"
})
@Testcontainers(disabledWithoutDocker = true)
class JdbcWorkerRepositoryIntegrationTest {
    @Container
    private static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:17.6-alpine");

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private JdbcWorkerRepository repository;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @BeforeEach
    void createWorkerTables() {
        jdbcTemplate.execute("DROP TABLE IF EXISTS email_delivery");
        jdbcTemplate.execute("DROP TABLE IF EXISTS outbox_event");
        jdbcTemplate.execute("""
                CREATE TABLE outbox_event (
                    id uuid PRIMARY KEY,
                    aggregate_type varchar(40) NOT NULL,
                    aggregate_id uuid NOT NULL,
                    event_type varchar(60) NOT NULL,
                    payload jsonb NOT NULL,
                    status varchar(16) NOT NULL,
                    attempt_count integer NOT NULL,
                    next_retry_at timestamptz NOT NULL,
                    locked_until timestamptz,
                    last_error_code varchar(80),
                    lease_token uuid,
                    schema_version integer NOT NULL,
                    aggregate_version integer NOT NULL,
                    created_at timestamptz NOT NULL,
                    processed_at timestamptz
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE email_delivery (
                    id uuid PRIMARY KEY,
                    event_id uuid NOT NULL,
                    user_id uuid NOT NULL,
                    template_code varchar(60) NOT NULL,
                    recipient_email varchar(254) NOT NULL,
                    status varchar(16) NOT NULL,
                    provider_message_id varchar(255),
                    attempt_count integer NOT NULL,
                    sent_at timestamptz,
                    last_error_code varchar(80),
                    locked_until timestamptz,
                    lease_token uuid,
                    next_retry_at timestamptz NOT NULL,
                    created_at timestamptz NOT NULL DEFAULT now()
                )
                """);
    }

    @Test
    void outboxLeaseFencesPreviousOwnerAfterExpiredClaimIsRecovered() {
        UUID eventId = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO outbox_event
                    (id, aggregate_type, aggregate_id, event_type, payload, status, attempt_count,
                     next_retry_at, schema_version, aggregate_version, created_at)
                VALUES (?, 'INTERVIEW', ?, 'interview.expired', '{"interviewId":"x"}',
                        'PENDING', 0, now(), 1, 0, now())
                """, eventId, UUID.randomUUID());

        OutboxClaim first = repository.claimOutbox(20, Duration.ofSeconds(120));
        assertEquals(1, first.events().size());
        assertTrue(repository.claimOutbox(20, Duration.ofSeconds(120)).events().isEmpty());
        jdbcTemplate.update("UPDATE outbox_event SET locked_until = now() - interval '1 second' WHERE id = ?", eventId);

        OutboxClaim recovered = repository.claimOutbox(20, Duration.ofSeconds(120));

        assertEquals(1, recovered.events().size());
        assertNotEquals(first.leaseToken(), recovered.leaseToken());
        assertFalse(repository.markOutboxDone(eventId, first.leaseToken()));
        assertTrue(repository.markOutboxDone(eventId, recovered.leaseToken()));
        assertEquals("DONE", jdbcTemplate.queryForObject("SELECT status FROM outbox_event WHERE id = ?", String.class,
                eventId));
    }

    @Test
    void emailLeaseFencesPreviousOwnerBeforeSentAcknowledgement() {
        UUID deliveryId = UUID.randomUUID();
        jdbcTemplate.update("""
                INSERT INTO email_delivery
                    (id, event_id, user_id, template_code, recipient_email, status, attempt_count, next_retry_at)
                VALUES (?, ?, ?, 'APPLICATION_RESULT_HIRED', 'candidate@example.test', 'PENDING', 0, now())
                """, deliveryId, UUID.randomUUID(), UUID.randomUUID());

        EmailClaim first = repository.claimEmailDeliveries(20, Duration.ofSeconds(120));
        assertEquals(1, first.deliveries().size());
        jdbcTemplate.update("UPDATE email_delivery SET locked_until = now() - interval '1 second' WHERE id = ?",
                deliveryId);
        EmailClaim recovered = repository.claimEmailDeliveries(20, Duration.ofSeconds(120));

        assertNotEquals(first.leaseToken(), recovered.leaseToken());
        assertFalse(repository.markEmailSent(deliveryId, first.leaseToken(), "<old@example.test>"));
        assertTrue(repository.markEmailSent(deliveryId, recovered.leaseToken(), "<new@example.test>"));
        assertEquals("SENT", jdbcTemplate.queryForObject("SELECT status FROM email_delivery WHERE id = ?", String.class,
                deliveryId));
    }
}
