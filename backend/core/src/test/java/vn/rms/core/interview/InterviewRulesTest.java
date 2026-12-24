package vn.rms.core.interview;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.rms.core.identity.IdentityAuthException;

class InterviewRulesTest {
    private static final Instant NOW = Instant.parse("2026-12-21T12:00:00Z");
    private static final UUID CANDIDATE = UUID.fromString("10000000-0000-4000-8000-000000000001");
    private static final UUID INTERVIEWER = UUID.fromString("10000000-0000-4000-8000-000000000002");

    @Test
    void scheduleRequiresFutureAndValidDurationAndDistinctParticipants() {
        Instant start = NOW.plusSeconds(3600);
        InterviewRules.validateSchedule(start, start.plusSeconds(900), CANDIDATE, List.of(INTERVIEWER), NOW);
        InterviewRules.validateSchedule(start, start.plusSeconds(7200), CANDIDATE, List.of(INTERVIEWER), NOW);
        assertThatThrownBy(() -> InterviewRules.validateSchedule(start, start.plusSeconds(899), CANDIDATE,
                List.of(INTERVIEWER), NOW)).isInstanceOf(IdentityAuthException.class);
        assertThatThrownBy(() -> InterviewRules.validateSchedule(start, start.plusSeconds(7201), CANDIDATE,
                List.of(INTERVIEWER), NOW)).isInstanceOf(IdentityAuthException.class);
        assertThatThrownBy(() -> InterviewRules.validateSchedule(start, start.plusSeconds(900), CANDIDATE,
                List.of(CANDIDATE), NOW)).isInstanceOf(IdentityAuthException.class);
        assertThatThrownBy(() -> InterviewRules.validateSchedule(start, start.plusSeconds(900), CANDIDATE,
                List.of(INTERVIEWER, INTERVIEWER), NOW)).isInstanceOf(IdentityAuthException.class);
    }

    @Test
    void joinWindowRequiresAtLeastOneWholeSecondAndCapsTokenAtFiveMinutes() {
        Instant start = NOW.plusSeconds(600);
        Instant end = start.plusSeconds(3600);
        assertThat(InterviewRules.joinTtlSeconds(start, end, "CONFIRMED", NOW)).isEqualTo(300);
        assertThat(InterviewRules.joinTtlSeconds(start, end, "CONFIRMED", end.plusSeconds(1799))).isEqualTo(1);
        assertThatThrownBy(() -> InterviewRules.joinTtlSeconds(start, end, "CONFIRMED", NOW.minusMillis(1)))
                .isInstanceOf(IdentityAuthException.class);
        assertThatThrownBy(() -> InterviewRules.joinTtlSeconds(start, end, "CONFIRMED", end.plusMillis(1_799_001)))
                .isInstanceOf(IdentityAuthException.class);
        assertThatThrownBy(() -> InterviewRules.joinTtlSeconds(start, end, "CONFIRMED", end.plusSeconds(1800)))
                .isInstanceOfSatisfying(IdentityAuthException.class, failure ->
                        assertThat(failure.code()).isEqualTo("TIME_CONFLICT"));
        assertThatThrownBy(() -> InterviewRules.joinTtlSeconds(start, end, "PROPOSED", NOW))
                .isInstanceOf(IdentityAuthException.class);
    }
}
