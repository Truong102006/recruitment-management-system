package vn.rms.worker;

import java.time.Instant;
import java.util.UUID;
import tools.jackson.databind.JsonNode;

public record OutboxEventRecord(
        UUID id,
        String aggregateType,
        UUID aggregateId,
        String eventType,
        JsonNode payload,
        int attemptCount,
        Instant createdAt) {
}
