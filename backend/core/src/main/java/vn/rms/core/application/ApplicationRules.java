package vn.rms.core.application;

import java.text.Normalizer;
import java.util.Set;
import java.util.UUID;
import vn.rms.core.application.ApplicationModels.CvChangeRequest;

public final class ApplicationRules {
    private static final Set<String> STATUSES = Set.of("SUBMITTED", "SCREENING", "SHORTLISTED",
            "INTERVIEW_SCHEDULED", "INTERVIEWED", "HIRED", "REJECTED", "WITHDRAWN");

    private ApplicationRules() {
    }

    public static UUID uuidV4(String value, String field) {
        try {
            UUID id = UUID.fromString(value);
            if (id.version() != 4) throw new IllegalArgumentException();
            return id;
        } catch (RuntimeException invalid) {
            throw ApplicationException.validation(field + " must be a UUID version 4");
        }
    }

    public static void validatePage(int page, int pageSize) {
        if (page < 1 || pageSize < 1 || pageSize > 100) {
            throw ApplicationException.validation("Invalid pagination");
        }
    }

    public static String validateStatus(String status) {
        if (status == null) return null;
        if (!STATUSES.contains(status)) throw ApplicationException.validation("Invalid application status");
        return status;
    }

    public static String normalizeCoverLetter(String value) {
        if (value == null) return null;
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFC);
        if (normalized.codePointCount(0, normalized.length()) > 3000) {
            throw ApplicationException.validation("Cover letter is too long");
        }
        return normalized.isEmpty() ? null : normalized;
    }

    public static String normalizeRequiredText(String value, int maxCodePoints) {
        if (value == null) throw ApplicationException.validation("Required text is missing");
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFC);
        if (normalized.isEmpty() || normalized.codePointCount(0, normalized.length()) > maxCodePoints) {
            throw ApplicationException.validation("Required text has invalid length");
        }
        return normalized;
    }

    public static void validateIdempotencyKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 100 || !key.equals(key.trim())) {
            throw ApplicationException.validation("Invalid idempotency key");
        }
    }

    public static int expectVersion(int expected, int actual) {
        if (expected < 0) throw ApplicationException.validation("Version must be a non-negative integer");
        if (expected != actual) throw ApplicationException.conflict("VERSION_CONFLICT", "Resource version has changed");
        if (actual == Integer.MAX_VALUE) throw ApplicationException.conflict("STATE_CONFLICT", "Resource version cannot advance");
        return actual + 1;
    }

    public static String reviewTarget(String current, String requested, int expectedVersion, int actualVersion) {
        expectVersion(expectedVersion, actualVersion);
        boolean allowed = ("SUBMITTED".equals(current) && "SCREENING".equals(requested))
                || ("SCREENING".equals(current) && "SHORTLISTED".equals(requested));
        if (!allowed) throw ApplicationException.conflict("STATE_CONFLICT", "Application transition is not allowed");
        return requested;
    }

    public static void validateWithdraw(String status, int expectedVersion, int actualVersion) {
        expectVersion(expectedVersion, actualVersion);
        if (Set.of("HIRED", "REJECTED", "WITHDRAWN").contains(status)) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Application transition is not allowed");
        }
    }

    public static boolean directCvReplace(String status, UUID selectedCv, UUID currentCv, int expectedVersion,
            int actualVersion, boolean pending) {
        expectVersion(expectedVersion, actualVersion);
        if (selectedCv.equals(currentCv) || pending) {
            throw ApplicationException.conflict("STATE_CONFLICT", "CV change is not allowed");
        }
        if ("SUBMITTED".equals(status)) return true;
        if ("SCREENING".equals(status)) return false;
        throw ApplicationException.conflict("STATE_CONFLICT", "CV change is not allowed");
    }

    public static void validateCvReview(UUID applicationId, UUID candidateId, String status, CvChangeRequest request,
            int applicationVersion, int actualApplicationVersion, int requestVersion, UUID currentCv) {
        expectVersion(applicationVersion, actualApplicationVersion);
        expectVersion(requestVersion, request.version());
        if (!"SCREENING".equals(status) || !"PENDING".equals(request.status())
                || !request.applicationId().equals(applicationId) || !request.candidateId().equals(candidateId)
                || !request.baseCvId().equals(currentCv) || request.newCvId().equals(currentCv)) {
            throw ApplicationException.conflict("STATE_CONFLICT", "CV change is not allowed");
        }
    }
}
