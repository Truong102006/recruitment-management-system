package com.rms.rules;

import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

public final class EvaluationRules {
    public enum Attendance { UNKNOWN, ATTENDED, ABSENT }
    public enum Recommendation { HIRE, HOLD, REJECT }
    public enum Outcome { COMPLETED, NO_SHOW }
    public record Participant(boolean interviewer, Attendance attendance, boolean scored) {}

    private EvaluationRules() {}

    public static String validateScorecard(
            double technical, double communication, double fit, Recommendation recommendation,
            String note, boolean open, Attendance interviewerAttendance) {
        if (!open || interviewerAttendance != Attendance.ATTENDED) {
            throw new IllegalStateException("STATE_CONFLICT");
        }
        if (!validScore(technical) || !validScore(communication) || !validScore(fit)
                || recommendation == null || note == null) {
            throw new IllegalArgumentException("VALIDATION_FAILED");
        }
        String normalized = Normalizer.normalize(note.strip(), Normalizer.Form.NFC);
        if (normalized.isEmpty() || normalized.codePointCount(0, normalized.length()) > 5000) {
            throw new IllegalArgumentException("VALIDATION_FAILED");
        }
        return normalized;
    }

    public static Outcome finish(
            Outcome requested, List<Participant> people, Instant end, Instant now) {
        var team = people.stream().filter(Participant::interviewer).toList();
        var candidate = people.stream().filter(person -> !person.interviewer()).findFirst().orElseThrow();
        if (requested == Outcome.NO_SHOW) {
            if (now.isBefore(end.plus(Duration.ofMinutes(30))) ||
                    (candidate.attendance() != Attendance.ABSENT &&
                            (team.isEmpty() || team.stream().anyMatch(person -> person.attendance() != Attendance.ABSENT)))) {
                throw new IllegalStateException("STATE_CONFLICT");
            }
            return Outcome.NO_SHOW;
        }
        var attended = team.stream().filter(person -> person.attendance() == Attendance.ATTENDED).toList();
        if (now.isBefore(end) || candidate.attendance() != Attendance.ATTENDED || attended.isEmpty()
                || people.stream().anyMatch(person -> person.attendance() == Attendance.UNKNOWN)
                || attended.stream().anyMatch(person -> !person.scored())) {
            throw new IllegalStateException("STATE_CONFLICT");
        }
        return Outcome.COMPLETED;
    }

    private static boolean validScore(double value) {
        return value >= 1 && value <= 5 && value == Math.rint(value);
    }
}
