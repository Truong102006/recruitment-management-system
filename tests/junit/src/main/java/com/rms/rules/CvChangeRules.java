package com.rms.rules;

import java.util.Objects;

/**
 * Sample Java domain rules mirroring apps/api/src/modules/application/rules/cv-change.rules.ts
 * for Lab 2 Function4 & Lab 3 JUnit 5 Automation.
 */
public final class CvChangeRules {

    public enum ApplicationStatus {
        SUBMITTED, SCREENING, SHORTLISTED, INTERVIEW_SCHEDULED, INTERVIEWED, HIRED, REJECTED, WITHDRAWN
    }

    public static final class RuleException extends RuntimeException {
        private final String code;

        public RuleException(String code, String message) {
            super(message);
            this.code = code;
        }

        public String getCode() {
            return code;
        }
    }

    public record ApplicationSnapshot(
            String applicationId,
            String candidateId,
            ApplicationStatus status,
            int version,
            String currentCvVersionId
    ) {}

    public record CvSnapshot(String cvId, String candidateId, boolean ready) {}

    public record RequestDecision(String kind, String newCvId, int nextApplicationVersion) {}

    private CvChangeRules() {}

    public static RequestDecision decideCvChangeRequest(
            ApplicationSnapshot app,
            int expectedVersion,
            CvSnapshot selectedCv,
            boolean hasPendingRequest
    ) {
        if (expectedVersion < 0) {
            throw new RuleException("VALIDATION_FAILED", "expectedVersion must be >= 0");
        }
        if (selectedCv == null || !Objects.equals(selectedCv.candidateId(), app.candidateId())) {
            throw new RuleException("RESOURCE_NOT_FOUND", "CV not found for candidate");
        }
        if (!selectedCv.ready()) {
            throw new RuleException("STATE_CONFLICT", "Selected CV is not READY");
        }
        if (app.version() != expectedVersion) {
            throw new RuleException("VERSION_CONFLICT", "Application version mismatch");
        }
        if (Objects.equals(selectedCv.cvId(), app.currentCvVersionId())) {
            throw new RuleException("STATE_CONFLICT", "New CV must differ from current CV");
        }
        if (app.status() == ApplicationStatus.SUBMITTED) {
            if (hasPendingRequest) {
                throw new RuleException("STATE_CONFLICT", "Unexpected pending request in SUBMITTED");
            }
            return new RequestDecision("DIRECT_REPLACE", selectedCv.cvId(), app.version() + 1);
        }
        if (app.status() == ApplicationStatus.SCREENING) {
            if (hasPendingRequest) {
                throw new RuleException("STATE_CONFLICT", "Already has PENDING CV change request");
            }
            return new RequestDecision("CREATE_REQUEST", selectedCv.cvId(), app.version());
        }
        throw new RuleException("STATE_CONFLICT", "Cannot change CV in status " + app.status());
    }
}
