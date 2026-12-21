package com.rms.rules;

import java.time.Duration;
import java.time.Instant;

public final class JoinAccessRules {
    private JoinAccessRules() {}

    public static long ttlSeconds(String status, Instant start, Instant end, Instant now,
                                  boolean assigned, boolean active, boolean companyApproved) {
        if (!assigned || !active || !companyApproved) {
            throw new IllegalArgumentException("ACTION_FORBIDDEN");
        }
        if (!"CONFIRMED".equals(status)) {
            throw new IllegalArgumentException("STATE_CONFLICT");
        }
        long remaining = Duration.between(now, end.plusSeconds(1800)).getSeconds();
        if (now.isBefore(start.minusSeconds(600)) || remaining < 1) {
            throw new IllegalArgumentException("TIME_CONFLICT");
        }
        return Math.min(300, remaining);
    }
}
