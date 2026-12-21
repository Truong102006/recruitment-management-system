package com.rms.rules;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;

public final class InterviewScheduleRules {
    private InterviewScheduleRules() {}

    public record Slot(Instant start, Instant end) {}

    public static void validate(Instant now, Slot proposed, String candidateId,
                                List<String> interviewerIds, List<Slot> occupied) {
        Duration length = Duration.between(proposed.start(), proposed.end());
        var distinct = new HashSet<>(interviewerIds);
        if (!proposed.start().isAfter(now)
                || length.compareTo(Duration.ofMinutes(15)) < 0
                || length.compareTo(Duration.ofMinutes(120)) > 0
                || candidateId == null || candidateId.isBlank()
                || distinct.isEmpty() || interviewerIds.size() > 10
                || distinct.size() != interviewerIds.size() || distinct.contains(candidateId)) {
            throw new IllegalArgumentException("VALIDATION_FAILED");
        }
        for (Slot slot : occupied) {
            if (slot.start().isBefore(proposed.end()) && proposed.start().isBefore(slot.end())) {
                throw new IllegalArgumentException("TIME_CONFLICT");
            }
        }
    }
}
