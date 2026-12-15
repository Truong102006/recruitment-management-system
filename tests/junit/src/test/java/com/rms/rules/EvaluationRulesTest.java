package com.rms.rules;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.rms.rules.EvaluationRules.Attendance.*;
import static com.rms.rules.EvaluationRules.Outcome.*;
import static com.rms.rules.EvaluationRules.Recommendation.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 2 Function7 — validateEvaluationAndCompletion")
class EvaluationRulesTest {
    private final Instant end = Instant.parse("2026-10-20T03:00:00Z");
    private final EvaluationRules.Participant candidate = new EvaluationRules.Participant(false, ATTENDED, false);
    private final EvaluationRules.Participant attended = new EvaluationRules.Participant(true, ATTENDED, true);

    @Test @DisplayName("UTCID01 (N) — nộp phiếu hợp lệ")
    void validScorecard() {
        assertEquals("Kỹ thuật tốt", EvaluationRules.validateScorecard(4, 5, 4, HIRE, "  Kỹ thuật tốt  ", true, ATTENDED));
    }

    @Test @DisplayName("UTCID02 (B) — chặn điểm 0, 6 và thập phân")
    void invalidScoreBoundaries() {
        for (double score : new double[]{0, 6, 3.5}) {
            assertThrows(IllegalArgumentException.class, () -> EvaluationRules.validateScorecard(score, 5, 4, HIRE, "Ổn", true, ATTENDED));
        }
    }

    @Test @DisplayName("UTCID03 (A) — bắt buộc khuyến nghị hợp lệ")
    void missingRecommendation() {
        assertThrows(IllegalArgumentException.class, () -> EvaluationRules.validateScorecard(4, 5, 4, null, "Ổn", true, ATTENDED));
    }

    @Test @DisplayName("UTCID04 (B) — chặn note rỗng hoặc dài 5001 code point")
    void invalidNote() {
        for (String note : List.of("   ", "😀".repeat(5001))) {
            assertThrows(IllegalArgumentException.class, () -> EvaluationRules.validateScorecard(4, 5, 4, HOLD, note, true, ATTENDED));
        }
    }

    @Test @DisplayName("UTCID05 (A) — chặn COMPLETED khi vắng, UNKNOWN hoặc thiếu phiếu")
    void incompleteAttendance() {
        assertThrows(IllegalStateException.class, () -> EvaluationRules.finish(COMPLETED,
                List.of(new EvaluationRules.Participant(false, ABSENT, false), attended), end, end));
        for (var person : List.of(new EvaluationRules.Participant(true, UNKNOWN, false),
                new EvaluationRules.Participant(true, ATTENDED, false))) {
            assertThrows(IllegalStateException.class, () -> EvaluationRules.finish(COMPLETED,
                    List.of(candidate, attended, person), end, end));
        }
    }

    @Test @DisplayName("UTCID06 (B) — NO_SHOW bị chặn trước endAt + 30 phút")
    void earlyNoShow() {
        var people = List.of(new EvaluationRules.Participant(false, ABSENT, false), attended);
        assertThrows(IllegalStateException.class, () -> EvaluationRules.finish(NO_SHOW, people, end, end.plusSeconds(1799)));
    }

    @Test @DisplayName("UTCID07 (A) — chặn sửa phiếu sau COMPLETED")
    void completedScorecardCannotBeChanged() {
        assertThrows(IllegalStateException.class, () -> EvaluationRules.validateScorecard(4, 5, 4, HIRE, "Ổn", false, ATTENDED));
    }

    @Test @DisplayName("UTCID08 (B) — NO_SHOW hợp lệ tại endAt + 30 phút")
    void noShowAtBoundary() {
        assertEquals(NO_SHOW, EvaluationRules.finish(NO_SHOW,
                List.of(new EvaluationRules.Participant(false, ABSENT, false), attended), end, end.plusSeconds(1800)));
        assertEquals(NO_SHOW, EvaluationRules.finish(NO_SHOW,
                List.of(candidate, new EvaluationRules.Participant(true, ABSENT, false)), end, end.plusSeconds(1801)));
    }

    @Test @DisplayName("UTCID09 (B) — điểm 1, note 1 và chốt đúng endAt")
    void minimumScoreAndNote() {
        assertEquals("é", EvaluationRules.validateScorecard(1, 1, 1, REJECT, "e\u0301", true, ATTENDED));
        assertEquals(COMPLETED, EvaluationRules.finish(COMPLETED, List.of(candidate, attended), end, end));
    }

    @Test @DisplayName("UTCID10 (B) — điểm 5 và note 5000 code point")
    void maximumScoreAndNote() {
        var note = "😀".repeat(5000);
        assertEquals(note, EvaluationRules.validateScorecard(5, 5, 5, HIRE, note, true, ATTENDED));
    }
}
