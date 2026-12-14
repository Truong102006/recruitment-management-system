package com.rms.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Sample JUnit 5 Unit Test aligned 1-1 with Lab 2 Function4 (UTCID01..UTCID10).
 * Phan Viet Thien (Module B) can extend/keep this and add CvUploadRulesTest + ModuleBApiTest.
 */
@DisplayName("Lab 3 — Function4: CvChangeRules (Sample Reference)")
class SampleCvChangeRulesTest {

    private final CvChangeRules.ApplicationSnapshot submittedApp =
            new CvChangeRules.ApplicationSnapshot("app-1", "cand-1", CvChangeRules.ApplicationStatus.SUBMITTED, 3, "cv-old");

    private final CvChangeRules.ApplicationSnapshot screeningApp =
            new CvChangeRules.ApplicationSnapshot("app-1", "cand-1", CvChangeRules.ApplicationStatus.SCREENING, 3, "cv-old");

    private final CvChangeRules.CvSnapshot validNewCv =
            new CvChangeRules.CvSnapshot("cv-new", "cand-1", true);

    @Test
    @DisplayName("UTCID01 (N): Direct replace CV in SUBMITTED status succeeds")
    void utcid01_directReplaceInSubmitted() {
        var decision = CvChangeRules.decideCvChangeRequest(submittedApp, 3, validNewCv, false);
        assertEquals("DIRECT_REPLACE", decision.kind());
        assertEquals("cv-new", decision.newCvId());
        assertEquals(4, decision.nextApplicationVersion());
    }

    @Test
    @DisplayName("UTCID02 (N): Create PENDING change request in SCREENING status succeeds")
    void utcid02_createRequestInScreening() {
        var decision = CvChangeRules.decideCvChangeRequest(screeningApp, 3, validNewCv, false);
        assertEquals("CREATE_REQUEST", decision.kind());
        assertEquals(3, decision.nextApplicationVersion());
    }

    @Test
    @DisplayName("UTCID03 (A): Reject change in SHORTLISTED status")
    void utcid03_rejectShortlisted() {
        var app = new CvChangeRules.ApplicationSnapshot("app-1", "cand-1", CvChangeRules.ApplicationStatus.SHORTLISTED, 3, "cv-old");
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(app, 3, validNewCv, false));
        assertEquals("STATE_CONFLICT", ex.getCode());
    }

    @Test
    @DisplayName("UTCID04 (A): Reject change in HIRED / WITHDRAWN terminal status")
    void utcid04_rejectTerminalStatus() {
        var app = new CvChangeRules.ApplicationSnapshot("app-1", "cand-1", CvChangeRules.ApplicationStatus.HIRED, 3, "cv-old");
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(app, 3, validNewCv, false));
        assertEquals("STATE_CONFLICT", ex.getCode());
    }

    @Test
    @DisplayName("UTCID05 (A): Reject selecting identical CV")
    void utcid05_rejectSameCv() {
        var sameCv = new CvChangeRules.CvSnapshot("cv-old", "cand-1", true);
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(submittedApp, 3, sameCv, false));
        assertEquals("STATE_CONFLICT", ex.getCode());
    }

    @Test
    @DisplayName("UTCID06 (A): Reject second request when already has PENDING request")
    void utcid06_rejectDuplicatePending() {
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(screeningApp, 3, validNewCv, true));
        assertEquals("STATE_CONFLICT", ex.getCode());
    }

    @Test
    @DisplayName("UTCID07 (A): Reject CV owned by another candidate")
    void utcid07_rejectOtherCandidateCv() {
        var foreignCv = new CvChangeRules.CvSnapshot("cv-new", "cand-other", true);
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(submittedApp, 3, foreignCv, false));
        assertEquals("RESOURCE_NOT_FOUND", ex.getCode());
    }

    @Test
    @DisplayName("UTCID08 (A): Reject stale expectedVersion")
    void utcid08_rejectStaleVersion() {
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(submittedApp, 2, validNewCv, false));
        assertEquals("VERSION_CONFLICT", ex.getCode());
    }

    @Test
    @DisplayName("UTCID09 (B): Reject negative expectedVersion = -1")
    void utcid09_rejectNegativeVersion() {
        var ex = assertThrows(CvChangeRules.RuleException.class,
                () -> CvChangeRules.decideCvChangeRequest(submittedApp, -1, validNewCv, false));
        assertEquals("VALIDATION_FAILED", ex.getCode());
    }

    @Test
    @DisplayName("UTCID10 (B): Allow minimum valid expectedVersion = 0 when app.version = 0")
    void utcid10_allowZeroVersionBoundary() {
        var appZero = new CvChangeRules.ApplicationSnapshot("app-1", "cand-1", CvChangeRules.ApplicationStatus.SUBMITTED, 0, "cv-old");
        var decision = CvChangeRules.decideCvChangeRequest(appZero, 0, validNewCv, false);
        assertEquals(1, decision.nextApplicationVersion());
    }
}
