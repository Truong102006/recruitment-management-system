package vn.rms.core.jobs;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class JobRules {
    private static final Set<String> JOB_TYPES = Set.of("FULL_TIME", "PART_TIME", "CONTRACT", "INTERNSHIP");
    private static final Set<String> WORKPLACE_MODES = Set.of("ON_SITE", "HYBRID", "REMOTE");
    private static final Set<String> CURRENCIES = Set.of("VND", "USD");

    private static final int TITLE_MIN = 10;
    private static final int TITLE_MAX = 150;
    private static final int DESCRIPTION_MIN = 100;
    private static final int DESCRIPTION_MAX = 10_000;
    private static final int LOCATION_MAX = 255;
    private static final int CLOSE_REASON_MAX = 500;

    private JobRules() {
    }

    public static String normalize(String value) {
        return value == null ? null : Normalizer.normalize(value.strip(), Normalizer.Form.NFC);
    }

    public static void validateCreate(JobRepository.CreateValues values, Instant now) {
        validateText(values.title(), false, "title", "Job title", TITLE_MIN, TITLE_MAX);
        validateText(values.description(), false, "description", "Job description", DESCRIPTION_MIN, DESCRIPTION_MAX);
        validateText(values.location(), false, "location", "Job location", 1, LOCATION_MAX);
        validateHeadcount(values.headcount(), false);
        validateEnum(values.jobType(), JOB_TYPES, false, "jobType", "Job type");
        validateEnum(values.workplaceMode(), WORKPLACE_MODES, false, "workplaceMode", "Workplace mode");
        validateDeadline(values.deadline(), now, false);
        validateSalary(values.salaryMin(), values.salaryMax(), values.currency());
    }

    public static void validateUpdate(JobPost current, JobRepository.UpdateValues values, Instant now) {
        if ("CLOSED".equals(current.status())) {
            throw JobException.conflict("Cannot update a closed job. Closed jobs cannot be modified or reopened.");
        }
        BigDecimal effectiveMin = values.salaryMinSet() ? values.salaryMin() : current.salaryMin();
        BigDecimal effectiveMax = values.salaryMaxSet() ? values.salaryMax() : current.salaryMax();
        String effectiveCurrency = values.currencySet() ? values.currency() : current.currency();

        if ("PUBLISHED".equals(current.status())) {
            if (values.titleSet() && !java.util.Objects.equals(values.title(), current.title())) {
                throw JobException.conflict("Cannot change the title of a published job.");
            }
            if (values.headcountSet() && !java.util.Objects.equals(values.headcount(), current.headcount())) {
                throw JobException.conflict("Cannot change the target headcount of a published job.");
            }
            if (values.jobTypeSet() && !java.util.Objects.equals(values.jobType(), current.jobType())) {
                throw JobException.conflict("Cannot change the job type of a published job.");
            }
            if (values.workplaceModeSet() && !java.util.Objects.equals(values.workplaceMode(), current.workplaceMode())) {
                throw JobException.conflict("Cannot change the workplace mode of a published job.");
            }
            if (values.descriptionSet()) validateText(values.description(), true, "description", "Job description", DESCRIPTION_MIN, DESCRIPTION_MAX);
            if (values.locationSet()) validateText(values.location(), true, "location", "Job location", 1, LOCATION_MAX);
            if (values.deadlineSet()) validateDeadline(values.deadline(), now, true);
            if (values.salaryMinSet() || values.salaryMaxSet() || values.currencySet()) {
                validateSalary(effectiveMin, effectiveMax, effectiveCurrency);
            }
            return;
        }

        if (values.titleSet() && values.title() != null) validateText(values.title(), false, "title", "Job title", TITLE_MIN, TITLE_MAX);
        if (values.descriptionSet() && values.description() != null) validateText(values.description(), false, "description", "Job description", DESCRIPTION_MIN, DESCRIPTION_MAX);
        if (values.locationSet() && values.location() != null) validateText(values.location(), false, "location", "Job location", 1, LOCATION_MAX);
        if (values.headcountSet() && values.headcount() != null) validateHeadcount(values.headcount(), false);
        if (values.jobTypeSet() && values.jobType() != null) validateEnum(values.jobType(), JOB_TYPES, false, "jobType", "Job type");
        if (values.workplaceModeSet() && values.workplaceMode() != null) validateEnum(values.workplaceMode(), WORKPLACE_MODES, false, "workplaceMode", "Workplace mode");
        if (values.deadlineSet() && values.deadline() != null) validateDeadline(values.deadline(), now, false);
        if (values.salaryMinSet() || values.salaryMaxSet() || values.currencySet()) {
            validateSalary(effectiveMin, effectiveMax, effectiveCurrency);
        }
    }

    public static void validatePublish(JobPost job, Instant deadline, Instant now) {
        validateText(job.title(), true, "title", "Job title", TITLE_MIN, TITLE_MAX);
        validateText(job.description(), true, "description", "Job description", DESCRIPTION_MIN, DESCRIPTION_MAX);
        validateText(job.location(), true, "location", "Job location", 1, LOCATION_MAX);
        validateHeadcount(job.headcount(), true);
        validateEnum(job.jobType(), JOB_TYPES, true, "jobType", "Job type");
        validateEnum(job.workplaceMode(), WORKPLACE_MODES, true, "workplaceMode", "Workplace mode");
        validateDeadline(deadline, now, true);
        validateSalary(job.salaryMin(), job.salaryMax(), job.currency());
    }

    public static void validateCloseReason(String reason) {
        if (reason == null || reason.isBlank()) {
            throw JobException.validation("Close reason is required.", "reason", "Close reason cannot be empty");
        }
        if (reason.codePointCount(0, reason.length()) > CLOSE_REASON_MAX) {
            throw JobException.validation("Close reason is too long.", "reason",
                    "Close reason must not exceed " + CLOSE_REASON_MAX + " characters");
        }
    }

    public static void validateSkillIds(List<java.util.UUID> skillIds) {
        if (skillIds != null && skillIds.size() > 50) {
            throw JobException.validation("Validation failed", "skillIds", "The skillIds field must contain no more than 50 elements");
        }
        if (skillIds != null && skillIds.stream().distinct().count() != skillIds.size()) {
            throw JobException.validation("Validation failed", "skillIds", "All skillIds elements must be unique");
        }
    }

    private static void validateText(String value, boolean required, String field, String label, int min, int max) {
        if (value == null || value.isBlank()) {
            if (required) throw JobException.validation(label + " is required.", field, label + " cannot be empty");
            return;
        }
        int length = value.codePointCount(0, value.length());
        if (length < min || length > max) {
            String maxDisplay = field.equals("description") ? "10,000" : Integer.toString(max);
            throw JobException.validation(label + " must be between " + min + " and " + maxDisplay + " characters.",
                    field, "Length must be between " + min + " and " + maxDisplay + " characters");
        }
    }

    private static void validateHeadcount(Integer headcount, boolean required) {
        if (headcount == null) {
            if (required) throw JobException.validation("Headcount is required.", "headcount", "Headcount cannot be empty");
            return;
        }
        if (headcount < 1 || headcount > 100) {
            throw JobException.validation("Headcount must be an integer between 1 and 100.", "headcount", "Headcount must be between 1 and 100");
        }
    }

    private static void validateEnum(String value, Set<String> allowed, boolean required, String field, String label) {
        if (value == null || value.isBlank()) {
            if (required) throw JobException.validation(label + " is required.", field, label + " cannot be empty");
            return;
        }
        if (!allowed.contains(value)) {
            String message = field.equals("jobType") ? "Job type is invalid" : "Workplace mode is invalid";
            throw JobException.validation("Invalid " + field + " '" + value + "'.", field, message);
        }
    }

    private static void validateDeadline(Instant deadline, Instant now, boolean required) {
        if (deadline == null) {
            if (required) throw JobException.validation("Application deadline is required.", "deadline", "Deadline cannot be empty");
            return;
        }
        if (!deadline.isAfter(now)) {
            throw JobException.validation("Application deadline must be in the future.", "deadline", "Deadline must be after current time");
        }
    }

    private static void validateSalary(BigDecimal min, BigDecimal max, String currency) {
        boolean hasMin = min != null;
        boolean hasMax = max != null;
        boolean hasCurrency = currency != null && !currency.isBlank();
        if (!hasMin && !hasMax && !hasCurrency) return;
        if (!hasMin || !hasMax || !hasCurrency) {
            throw JobException.validation("Salary must specify all three fields (salaryMin, salaryMax, currency) or leave all three empty.",
                    "salary", "Partial salary specification is invalid");
        }
        String normalizedCurrency = currency.strip().toUpperCase(Locale.ROOT);
        if (!CURRENCIES.contains(normalizedCurrency)) {
            throw JobException.validation("Invalid currency '" + currency + "'. Allowed currencies are: VND, USD.",
                    "currency", "Currency must be VND or USD");
        }
        if (min.signum() < 0) throw JobException.validation("salaryMin must be a non-negative number.", "salaryMin", "salaryMin must be >= 0");
        if (max.signum() < 0) throw JobException.validation("salaryMax must be a non-negative number.", "salaryMax", "salaryMax must be >= 0");
        if (min.compareTo(max) > 0) throw JobException.validation("salaryMin cannot exceed salaryMax.", "salaryMin", "salaryMin must be <= salaryMax");
    }
}
