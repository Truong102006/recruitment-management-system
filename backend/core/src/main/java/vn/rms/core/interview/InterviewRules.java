package vn.rms.core.interview;

import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;
import vn.rms.core.identity.IdentityAuthException;

public final class InterviewRules {
    private InterviewRules() {}

    public static void validateSchedule(Instant start, Instant end, UUID candidateId,
            List<UUID> interviewerIds, Instant now) {
        if (start == null || !start.isAfter(now)) throw validation("Interview start time must be in the future");
        if (end == null || !end.isAfter(start)) throw validation("Interview end time must be strictly after start time");
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(Duration.ofMinutes(15)) < 0 || duration.compareTo(Duration.ofMinutes(120)) > 0) {
            throw validation("Interview duration must be between 15 and 120 minutes");
        }
        if (candidateId == null) throw validation("Interview must have an assigned candidate");
        if (interviewerIds == null || interviewerIds.isEmpty()) {
            throw validation("Interview must have at least one interviewer");
        }
        if (interviewerIds.size() > 10) throw validation("Interview cannot have more than 10 interviewers");
        HashSet<UUID> unique = new HashSet<>(interviewerIds);
        if (unique.size() != interviewerIds.size()) throw validation("Interviewer list contains duplicates");
        if (unique.contains(candidateId)) throw validation("Candidate cannot be an interviewer for their own interview");
        if (unique.contains(null)) throw validation("Interviewer id is required");
    }

    public static long joinTtlSeconds(Instant start, Instant end, String status, Instant now) {
        if (!"CONFIRMED".equals(status)) throw conflict("STATE_CONFLICT", "Cannot join an interview that is not CONFIRMED");
        Instant windowStart = start.minus(Duration.ofMinutes(10));
        Instant windowEnd = end.plus(Duration.ofMinutes(30));
        if (now.isBefore(windowStart)) {
            throw conflict("TIME_CONFLICT", "Interview room is not open yet (opens 10 minutes before start)");
        }
        long seconds = Duration.between(now, windowEnd).toMillis() / 1000;
        if (seconds < 1) throw conflict("TIME_CONFLICT", "Interview room has expired (closes 30 minutes after end time)");
        return Math.min(300, seconds);
    }

    private static IdentityAuthException validation(String message) {
        return new IdentityAuthException(400, "VALIDATION_FAILED", message);
    }

    private static IdentityAuthException conflict(String code, String message) {
        return new IdentityAuthException(409, code, message);
    }
}
