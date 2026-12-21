package com.rms.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.stream.IntStream;

import static com.rms.rules.InterviewScheduleRules.validate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 2 Function5 — Interview schedule")
class InterviewScheduleRulesTest {
    private static final Instant NOW = Instant.parse("2026-06-01T09:00:00Z");
    private static final Instant START = NOW.plusSeconds(3600);
    private static final List<String> PANEL = List.of("interviewer");

    private static InterviewScheduleRules.Slot slot(Instant start, long minutes) {
        return new InterviewScheduleRules.Slot(start, start.plusSeconds(minutes * 60));
    }

    private static void invalid(Instant start, int minutes, List<String> panel) {
        var error = assertThrows(IllegalArgumentException.class,
                () -> validate(NOW, slot(start, minutes), "candidate", panel, List.of()));
        assertEquals("VALIDATION_FAILED", error.getMessage());
    }

    @Test @DisplayName("UTCID01 — 45-minute future schedule with a free slot")
    void normal() {
        assertDoesNotThrow(() -> validate(NOW, slot(START, 45), "candidate", PANEL, List.of()));
    }

    @Test @DisplayName("UTCID02 — start at or before the current time")
    void pastOrNow() {
        invalid(NOW, 45, PANEL);
        invalid(NOW.minusSeconds(1), 45, PANEL);
    }

    @Test @DisplayName("UTCID03 — duration below 15 minutes")
    void belowMinimum() {
        invalid(START, 14, PANEL);
    }

    @Test @DisplayName("UTCID04 — duration above 120 minutes")
    void aboveMaximum() {
        invalid(START, 121, PANEL);
    }

    @Test @DisplayName("UTCID05 — zero or more than ten interviewers")
    void panelBounds() {
        invalid(START, 45, List.of());
        invalid(START, 45, IntStream.range(0, 11).mapToObj(Integer::toString).toList());
    }

    @Test @DisplayName("UTCID06 — duplicate or self-interview")
    void uniquePanel() {
        invalid(START, 45, List.of("interviewer", "interviewer"));
        invalid(START, 45, List.of("candidate"));
    }

    @Test @DisplayName("UTCID07 — overlapping confirmed reservation")
    void overlap() {
        var error = assertThrows(IllegalArgumentException.class, () -> validate(NOW,
                slot(START, 45), "candidate", PANEL, List.of(slot(START.plusSeconds(60), 45))));
        assertEquals("TIME_CONFLICT", error.getMessage());
    }

    @Test @DisplayName("UTCID08 — adjacent half-open slots")
    void adjacent() {
        assertDoesNotThrow(() -> validate(NOW, slot(START, 45), "candidate", PANEL,
                List.of(slot(START.minusSeconds(3600), 60), slot(START.plusSeconds(2700), 45))));
    }

    @Test @DisplayName("UTCID09 — exactly 15 minutes")
    void minimum() {
        assertDoesNotThrow(() -> validate(NOW, slot(START, 15), "candidate", PANEL, List.of()));
    }

    @Test @DisplayName("UTCID10 — exactly 120 minutes and ten distinct interviewers")
    void maximum() {
        assertDoesNotThrow(() -> validate(NOW, slot(START, 120), "candidate",
                IntStream.range(0, 10).mapToObj(Integer::toString).toList(), List.of()));
    }
}
