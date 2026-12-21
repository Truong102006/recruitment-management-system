package vn.rms.worker;

import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

public final class DeliveryRetryRules {
    private static final int[] BACKOFF_SECONDS = {10, 30, 120, 300, 900};
    public static final int MAX_ATTEMPTS = 6;

    private DeliveryRetryRules() {
    }

    public static Instant nextRetryAt(int attemptCount, Instant now) {
        if (attemptCount >= MAX_ATTEMPTS) {
            return null;
        }
        int index = Math.min(Math.max(attemptCount - 1, 0), BACKOFF_SECONDS.length - 1);
        int baseSeconds = BACKOFF_SECONDS[index];
        int jitterSeconds = (int) Math.floor(ThreadLocalRandom.current().nextDouble() * baseSeconds * 0.2);
        return now.plusSeconds(baseSeconds + jitterSeconds);
    }
}
