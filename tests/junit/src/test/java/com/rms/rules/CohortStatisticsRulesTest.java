package com.rms.rules;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.rms.rules.CohortStatisticsRules.Role.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Lab 2 Function8 — computeCohortStatistics")
class CohortStatisticsRulesTest {
    private final Instant from = Instant.parse("2026-10-01T00:00:00Z");
    private final Instant to = from.plus(30, ChronoUnit.DAYS);
    private final List<CohortStatisticsRules.Job> jobs = List.of(
            new CohortStatisticsRules.Job("job1", "company1", from),
            new CohortStatisticsRules.Job("job2", "company2", from),
            new CohortStatisticsRules.Job("job-old", "company1", from.minusMillis(1)),
            new CohortStatisticsRules.Job("job-end", "company1", to));
    private final List<CohortStatisticsRules.Application> applications = List.of(
            new CohortStatisticsRules.Application("app1", "job1", from),
            new CohortStatisticsRules.Application("app2", "job1", to.minusMillis(1)),
            new CohortStatisticsRules.Application("app-out", "job1", to),
            new CohortStatisticsRules.Application("app-other", "job2", from));
    private final List<CohortStatisticsRules.History> events = List.of(
            new CohortStatisticsRules.History("app1", "INTERVIEW_SCHEDULED", from.plusSeconds(10)),
            new CohortStatisticsRules.History("app1", "SHORTLISTED", from.plusSeconds(20)),
            new CohortStatisticsRules.History("app1", "INTERVIEW_SCHEDULED", from.plusSeconds(30)));

    private CohortStatisticsRules.Report report(CohortStatisticsRules.Role role, String company,
                                                String job, boolean drillDown, Instant until) {
        return CohortStatisticsRules.compute(role, Set.of("company1"), company, job, drillDown,
                from, until, to, "INTERVIEW_SCHEDULED", jobs, applications, events);
    }

    @Test @DisplayName("UTCID01 (N) — cohort hợp lệ và tỷ lệ công ty")
    void validCompanyCohort() {
        var result = report(RECRUITER, "company1", "job1", false, to);
        assertEquals(2, result.denominator());
        assertEquals(50.0, result.rate());
    }

    @Test @DisplayName("UTCID02 (B) — từ chối 367 ngày")
    void tooLong() {
        assertThrows(IllegalArgumentException.class, () -> report(ADMIN, null, null, false, from.plus(367, ChronoUnit.DAYS)));
    }

    @Test @DisplayName("UTCID03 (A) — từ chối ngày bằng nhau hoặc đảo")
    void reversedOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> report(ADMIN, null, null, false, from));
        assertThrows(IllegalArgumentException.class, () -> report(ADMIN, null, null, false, from.minusSeconds(1)));
    }

    @Test @DisplayName("UTCID04 (B) — mẫu số 0 trả null")
    void zeroDenominator() {
        var result = report(RECRUITER, "company1", "job-old", false, to);
        assertEquals(0, result.denominator());
        assertNull(result.rate());
    }

    @Test @DisplayName("UTCID05 (N) — hồ sơ quay lại mốc chỉ đếm một lần")
    void countsDistinctApplications() {
        assertEquals(1, report(RECRUITER, "company1", null, false, to).reached());
    }

    @Test @DisplayName("UTCID06 (A) — job ngoài công ty bị chặn")
    void crossCompanyJob() {
        assertThrows(SecurityException.class, () -> report(RECRUITER, "company1", "job2", false, to));
    }

    @Test @DisplayName("UTCID07 (A) — chặn CANDIDATE")
    void candidateForbidden() {
        assertThrows(SecurityException.class, () -> report(CANDIDATE, "company1", null, false, to));
    }

    @Test @DisplayName("UTCID08 (A) — ADMIN chỉ xem tổng hợp")
    void adminNoDrillDown() {
        assertEquals(3, report(ADMIN, null, null, false, to).denominator());
        assertThrows(SecurityException.class, () -> report(ADMIN, null, null, true, to));
    }

    @Test @DisplayName("UTCID09 (B) — chấp nhận đúng 366 ngày")
    void exactly366Days() {
        assertEquals(4, report(ADMIN, null, null, false, from.plus(366, ChronoUnit.DAYS)).denominator());
    }

    @Test @DisplayName("UTCID10 (N) — loại tin ngoài khoảng nửa mở")
    void excludesJobsOutsideRange() {
        assertEquals(1, report(RECRUITER, "company1", null, false, to).jobs());
    }
}
