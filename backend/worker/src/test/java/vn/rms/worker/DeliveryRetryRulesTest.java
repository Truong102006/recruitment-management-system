package vn.rms.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class DeliveryRetryRulesTest {
    @Test
    void returnsSourceBackoffWithAtMostTwentyPercentJitter() {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");

        assertWithin(now, DeliveryRetryRules.nextRetryAt(1, now), 10, 11);
        assertWithin(now, DeliveryRetryRules.nextRetryAt(2, now), 30, 35);
        assertWithin(now, DeliveryRetryRules.nextRetryAt(3, now), 120, 143);
        assertWithin(now, DeliveryRetryRules.nextRetryAt(4, now), 300, 359);
        assertWithin(now, DeliveryRetryRules.nextRetryAt(5, now), 900, 1079);
    }

    @Test
    void stopsAfterMaximumAttemptCount() {
        assertNull(DeliveryRetryRules.nextRetryAt(DeliveryRetryRules.MAX_ATTEMPTS,
                Instant.parse("2026-01-01T00:00:00Z")));
    }

    private static void assertWithin(Instant start, Instant actual, long minSeconds, long maxSeconds) {
        long delay = Duration.between(start, actual).toSeconds();
        assertEquals(true, delay >= minSeconds && delay <= maxSeconds,
                "retry delay was " + delay + " seconds");
    }
}
