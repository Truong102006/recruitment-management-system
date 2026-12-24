package vn.rms.core.jobs;

import static org.junit.jupiter.api.Assertions.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JobRulesTest {
    private static final Instant NOW = Instant.parse("2026-12-24T00:00:00Z");

    private void publish(String title, String description, Integer count, Instant deadline) {
        var job = new JobPost(null, null, "Company", null, title, description, "HCMC", count,
                "FULL_TIME", "REMOTE", null, null, null, deadline, "DRAFT", null, null, null, 0, NOW, NOW, null);
        JobRules.validatePublish(job, deadline, NOW);
    }

    @Test
    void publicationBoundaries() {
        var future = NOW.plusSeconds(1);
        String title = "t".repeat(10), description = "d".repeat(100);
        publish(title, description, 1, future);
        publish("😀".repeat(150), "d".repeat(10000), 100, future);
        for (String invalid : new String[]{null, " ", "t".repeat(9), "t".repeat(151)})
            assertThrows(JobException.class, () -> publish(invalid, description, 1, future));
        for (String invalid : new String[]{null, "d".repeat(99), "d".repeat(10001)})
            assertThrows(JobException.class, () -> publish(title, invalid, 1, future));
        for (Integer invalid : new Integer[]{null, 0, 101})
            assertThrows(JobException.class, () -> publish(title, description, invalid, future));
        for (Instant invalid : new Instant[]{null, NOW, NOW.minusSeconds(1)})
            assertThrows(JobException.class, () -> publish(title, description, 1, invalid));
    }

    private void salary(Integer min, Integer max, String currency) {
        JobRules.validateCreate(new JobRepository.CreateValues(null, null, null, null, null, null,
                min == null ? null : BigDecimal.valueOf(min), max == null ? null : BigDecimal.valueOf(max),
                currency, null), NOW);
    }

    @Test
    void salaryBasisPaths() {
        salary(null, null, null);
        salary(0, 0, "VND");
        salary(1, 2, " usd ");
        assertThrows(JobException.class, () -> salary(null, 2, "USD"));
        assertThrows(JobException.class, () -> salary(1, null, "USD"));
        assertThrows(JobException.class, () -> salary(1, 2, " "));
        assertThrows(JobException.class, () -> salary(1, 2, "EUR"));
        assertThrows(JobException.class, () -> salary(-1, 2, "USD"));
        assertThrows(JobException.class, () -> salary(0, -1, "USD"));
        assertThrows(JobException.class, () -> salary(2, 1, "USD"));
    }

    @Test
    void closeReasonAndSkillLimits() {
        JobRules.validateCloseReason("😀".repeat(500));
        for (String reason : new String[]{null, " "})
            assertThrows(JobException.class, () -> JobRules.validateCloseReason(reason));
        assertTrue(assertThrows(JobException.class, () -> JobRules.validateCloseReason("x".repeat(501)))
                .getMessage().contains("too long"));
        UUID id = UUID.randomUUID();
        JobRules.validateSkillIds(null);
        JobRules.validateSkillIds(List.of(id));
        assertThrows(JobException.class, () -> JobRules.validateSkillIds(List.of(id, id)));
        assertThrows(JobException.class, () -> JobRules.validateSkillIds(Collections.nCopies(51, id)));
    }
}
