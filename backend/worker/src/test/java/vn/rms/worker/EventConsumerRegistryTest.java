package vn.rms.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;

class EventConsumerRegistryTest {
    @Test
    void notificationExcerptPreservesWholeUnicodeCodePoints() {
        assertEquals("😀".repeat(999) + "…", EventConsumerRegistry.notificationExcerpt("😀".repeat(1001)));
        String limit = "a".repeat(999) + "😀";
        assertEquals(limit, EventConsumerRegistry.notificationExcerpt(limit));
        assertEquals("a".repeat(999) + "…", EventConsumerRegistry.notificationExcerpt(limit + "b"));
        assertEquals("a".repeat(999) + "…", EventConsumerRegistry.notificationExcerpt(limit + "b".repeat(2000)));
    }

    @Test
    void formatsVietnameseInterviewTimeLikeNestRuntime() {
        assertEquals("08:00:00 21/12/2026", EventConsumerRegistry.formatTime("2026-12-21T01:00:00Z"));
    }

    @Test
    void unknownEventHasNoConsumerSideEffect() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        EventConsumerRegistry registry = new EventConsumerRegistry(jdbcTemplate, mock(CvEventConsumer.class));
        var event = new OutboxEventRecord(java.util.UUID.randomUUID(), "RESOURCE", java.util.UUID.randomUUID(),
                "resource.changed", new tools.jackson.databind.ObjectMapper().createObjectNode(), 1,
                java.time.Instant.now());

        registry.consume(event);

        org.mockito.Mockito.verifyNoInteractions(jdbcTemplate);
    }
}
