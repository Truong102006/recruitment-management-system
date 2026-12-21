package vn.rms.api.jobs;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.jobs.JobException;
import vn.rms.core.jobs.JobPage;
import vn.rms.core.jobs.JobPost;
import vn.rms.core.jobs.JobRepository;
import vn.rms.core.jobs.JobRepository.CreateValues;
import vn.rms.core.jobs.JobRepository.UpdateValues;
import vn.rms.core.jobs.JobRules;
import vn.rms.core.jobs.JobSearchCriteria;

@Service
public class JobWorkflowService {
    private static final Set<String> JOB_TYPES = Set.of("FULL_TIME", "PART_TIME", "CONTRACT", "INTERNSHIP");
    private static final Set<String> WORKPLACE_MODES = Set.of("ON_SITE", "HYBRID", "REMOTE");
    private static final Map<String, List<String>> LOCATION_ALIASES = Map.ofEntries(
            Map.entry("Hồ Chí Minh", List.of("hồ chí minh", "ho chi minh", "hcm", "hcmc", "tp.hcm", "tp hcm", "tp. hcm", "tp. hồ chí minh", "tp hồ chí minh", "tp. ho chi minh", "tp ho chi minh", "ho chi minh city", "saigon", "sài gòn", "sai gon", "thành phố hồ chí minh", "thanh pho ho chi minh")),
            Map.entry("Hà Nội", List.of("hà nội", "ha noi", "hanoi", "hn", "tp hà nội", "tp ha noi", "ha noi city", "hanoi city", "thủ đô hà nội")),
            Map.entry("Đà Nẵng", List.of("đà nẵng", "da nang", "danang", "dn", "tp đà nẵng", "tp da nang", "da nang city")),
            Map.entry("Bình Dương", List.of("bình dương", "binh duong", "binhduong")),
            Map.entry("Bắc Ninh", List.of("bắc ninh", "bac ninh", "bacninh")),
            Map.entry("Đồng Nai", List.of("đồng nai", "dong nai", "dongnai", "biên hòa", "bien hoa")),
            Map.entry("Hải Phòng", List.of("hải phòng", "hai phong", "haiphong", "hp", "tp hải phòng", "tp hai phong")),
            Map.entry("Cần Thơ", List.of("cần thơ", "can tho", "cantho", "tp cần thơ", "tp can tho")),
            Map.entry("Bà Rịa - Vũng Tàu", List.of("bà rịa - vũng tàu", "ba ria - vung tau", "bà rịa vũng tàu", "ba ria vung tau", "vũng tàu", "vung tau", "vungtau", "bà rịa", "ba ria")),
            Map.entry("Thừa Thiên Huế", List.of("thừa thiên huế", "thua thien hue", "thừa thiên - huế", "thua thien - hue", "huế", "hue")),
            Map.entry("Quảng Ninh", List.of("quảng ninh", "quang ninh", "hạ long", "ha long")),
            Map.entry("Khánh Hòa", List.of("khánh hòa", "khanh hoa", "nha trang")),
            Map.entry("Lâm Đồng", List.of("lâm đồng", "lam dong", "đà lạt", "da lat", "dalat")));

    private final JobRepository repository;
    private final TransactionTemplate transactionTemplate;
    private final ObjectMapper objectMapper;

    public JobWorkflowService(JobRepository repository, TransactionTemplate transactionTemplate, ObjectMapper objectMapper) {
        this.repository = repository;
        this.transactionTemplate = transactionTemplate;
        this.objectMapper = objectMapper;
    }

    public JobPage<JobPost> searchPublicJobs(JobSearchRequest request) {
        int page = request.getPage() == null ? 1 : request.getPage();
        int pageSize = request.getPageSize() == null ? 20 : request.getPageSize();
        if (page < 1) throw JobException.validation("Validation failed", "page", "page must not be less than 1");
        if (pageSize < 1 || pageSize > 50) throw JobException.validation("Validation failed", "pageSize", "pageSize must be between 1 and 50");
        String q = normalizeQuery(request.getQ(), 200, "q");
        String location = normalizeQuery(request.getLocation(), 255, "location");
        String jobType = validateQueryEnum(request.getJobType(), JOB_TYPES, "jobType");
        String workplaceMode = validateQueryEnum(request.getWorkplaceMode(), WORKPLACE_MODES, "workplaceMode");
        String skillMatchMode = request.getSkillMatchMode();
        if (skillMatchMode != null && !Set.of("ANY", "ALL").contains(skillMatchMode)) {
            throw JobException.validation("Validation failed", "skillMatchMode", "skillMatchMode must be ANY or ALL");
        }
        List<UUID> skillIds = querySkillIds(request.getSkillIds());
        if (request.getSalaryMin() != null) validateQueryMoney(request.getSalaryMin(), "salaryMin");
        if (request.getSalaryMax() != null) validateQueryMoney(request.getSalaryMax(), "salaryMax");
        String currency = normalizeQuery(request.getCurrency(), 10, "currency");
        String sortBy = request.getSortBy() == null ? "publishedAt" : request.getSortBy();
        if (!Set.of("publishedAt", "createdAt", "deadline", "salaryMax").contains(sortBy)) {
            throw JobException.validation("Validation failed", "sortBy", "sortBy is invalid");
        }
        String sortOrder = request.getSortOrder() == null
                ? ("deadline".equals(sortBy) ? "asc" : "desc") : request.getSortOrder();
        if (!Set.of("asc", "desc").contains(sortOrder)) {
            throw JobException.validation("Validation failed", "sortOrder", "sortOrder is invalid");
        }
        JobSearchCriteria criteria = new JobSearchCriteria(page, pageSize, q,
                location == null ? List.of() : expandLocationVariants(location), jobType, workplaceMode,
                skillIds.stream().map(UUID::toString).toList(), skillMatchMode == null ? "ANY" : skillMatchMode,
                request.getSalaryMin(), request.getSalaryMax(), currency == null ? null : currency.toUpperCase(Locale.ROOT),
                sortBy, sortOrder);
        return repository.searchPublicJobs(criteria, Instant.now());
    }

    public void validateQueryParameters(Set<String> supplied, Set<String> allowed) {
        for (String field : supplied) {
            if (!allowed.contains(field)) {
                throw JobException.validation("Validation failed", field, field + " should not exist");
            }
        }
    }

    public JobPost getPublicJob(UUID jobId) {
        return repository.findPublicJob(jobId, Instant.now()).orElseThrow(() ->
                JobException.notFound("Job post '" + jobId + "' not found or not publicly available."));
    }

    public JobPage<JobPost> getCompanyJobs(UUID actorId, UUID companyId, Integer requestedPage, Integer requestedPageSize) {
        if (requestedPage != null && requestedPage < 1) {
            throw JobException.validation("Validation failed", "page", "page must not be less than 1");
        }
        if (requestedPageSize != null && (requestedPageSize < 1 || requestedPageSize > 50)) {
            throw JobException.validation("Validation failed", "pageSize", "pageSize must be between 1 and 50");
        }
        int page = requestedPage == null || requestedPage == 0 ? 1 : Math.max(1, requestedPage);
        int pageSize = requestedPageSize == null || requestedPageSize == 0 ? 20 : Math.min(50, Math.max(1, requestedPageSize));
        requireCompanyReadAccess(actorId, companyId);
        return repository.listCompanyJobs(companyId, page, pageSize);
    }

    public JobPost getCompanyJob(UUID actorId, UUID companyId, UUID jobId) {
        JobRepository.Company company = requireCompanyReadAccess(actorId, companyId);
        JobPost job = repository.findById(jobId).orElse(null);
        if (job == null || !job.companyId().equals(companyId)) {
            throw JobException.notFound("Job post '" + jobId + "' not found in company '" + companyId + "'.");
        }
        return job;
    }

    public JobPost createDraft(UUID actorId, JobMutationRequest request) {
        validateAllowedFields(request, Set.of("companyId", "title", "description", "location", "headcount", "jobType",
                "workplaceMode", "salaryMin", "salaryMax", "currency", "salary", "deadline", "skillIds"));
        validateBodyFields(request);
        UUID companyId = parseUuidV4(request.getCompanyId(), "companyId");
        validateNonNullableFields(request);
        NormalizedFields fields = normalizedFields(request);
        CreateValues values = new CreateValues(fields.title(), fields.description(), fields.location(),
                request.getHeadcount(), fields.jobType(), fields.workplaceMode(), fields.salaryMin(),
                fields.salaryMax(), fields.currency(), parseDeadline(request.getDeadline(), request.isDeadlineSet()));
        validateMoney(values.salaryMin(), "salaryMin");
        validateMoney(values.salaryMax(), "salaryMax");
        JobRules.validateCreate(values, Instant.now());
        List<UUID> skills = request.isSkillIdsSet() ? parseBodySkillIds(request.getSkillIds()) : List.of();
        JobRules.validateSkillIds(skills);

        return transactionTemplate.execute(status -> {
            requireActiveVerifiedAccount(actorId);
            JobRepository.Company company = repository.lockCompany(companyId)
                    .orElseThrow(() -> JobException.notFound("Company not found"));
            JobRepository.Membership membership = repository.findMembership(companyId, actorId, true).orElse(null);
            assertCanManage(company, membership);
            requireAvailableOwner(companyId, "Cannot manage jobs for a company without an available active owner.");
            assertActiveSkills(skills);
            JobPost created = repository.create(companyId, actorId, values);
            return skills.isEmpty() ? created : repository.replaceSkills(created.id(), skills);
        });
    }

    public JobPost updateJob(UUID actorId, UUID jobId, JobMutationRequest request) {
        validateAllowedFields(request, Set.of("version", "title", "description", "location", "headcount", "jobType",
                "workplaceMode", "salaryMin", "salaryMax", "currency", "salary", "deadline", "skillIds"));
        validateBodyFields(request);
        int version = requiredVersion(request.getVersion());
        validateNonNullableFields(request);
        NormalizedFields fields = normalizedFields(request);
        Instant deadline = parseDeadline(request.getDeadline(), request.isDeadlineSet());
        List<UUID> skills = request.isSkillIdsSet() ? parseBodySkillIds(request.getSkillIds()) : null;
        if (skills != null) JobRules.validateSkillIds(skills);
        validateMoney(fields.salaryMin(), "salaryMin");
        validateMoney(fields.salaryMax(), "salaryMax");

        return transactionTemplate.execute(status -> {
            requireActiveVerifiedAccount(actorId);
            JobPost initial = repository.findById(jobId).orElseThrow(() -> JobException.notFound("Job not found"));
            JobRepository.Company company = repository.lockCompany(initial.companyId())
                    .orElseThrow(() -> JobException.notFound("Company not found"));
            JobPost current = repository.lockById(jobId).orElseThrow(() ->
                    JobException.notFound("Job post '" + jobId + "' not found."));
            if (current.version() != version) throw versionConflict(version, current.version());
            JobRepository.Membership membership = repository.findMembership(current.companyId(), actorId, true).orElse(null);
            assertCanManage(company, membership);
            requireAvailableOwner(company.id(), "Cannot manage jobs for a company without an available active owner.");

            boolean salaryChanged = request.isSalaryMinSet() || request.isSalaryMaxSet() || request.isCurrencySet()
                    || (request.getSalary() != null && (request.getSalary().isMinSet() || request.getSalary().isMaxSet() || request.getSalary().isCurrencySet()));
            boolean minProvided = request.isSalaryMinSet() || request.getSalary() != null && request.getSalary().isMinSet();
            boolean maxProvided = request.isSalaryMaxSet() || request.getSalary() != null && request.getSalary().isMaxSet();
            boolean currencyProvided = request.isCurrencySet() || request.getSalary() != null && request.getSalary().isCurrencySet();
            BigDecimal effectiveMin = salaryChanged ? (minProvided ? fields.salaryMin() : current.salaryMin()) : null;
            BigDecimal effectiveMax = salaryChanged ? (maxProvided ? fields.salaryMax() : current.salaryMax()) : null;
            String effectiveCurrency = salaryChanged ? (currencyProvided ? fields.currency() : current.currency()) : null;
            UpdateValues persisted = new UpdateValues(fields.title(), request.isTitleSet(), fields.description(), request.isDescriptionSet(),
                    fields.location(), request.isLocationSet(), request.getHeadcount(), request.isHeadcountSet(),
                    fields.jobType(), request.isJobTypeSet(), fields.workplaceMode(), request.isWorkplaceModeSet(),
                    effectiveMin, salaryChanged, effectiveMax, salaryChanged, effectiveCurrency, salaryChanged,
                    deadline, request.isDeadlineSet(), null, null, null, null);
            JobRules.validateUpdate(current, persisted, Instant.now());
            if (skills != null) assertActiveSkills(skills);
            JobPost updated = repository.update(jobId, version, persisted);
            return skills == null ? updated : repository.replaceSkills(jobId, skills);
        });
    }

    public JobPost publishJob(UUID actorId, UUID jobId, JobMutationRequest request) {
        validateAllowedFields(request, Set.of("version", "deadline"));
        validateBodyFields(request);
        int version = requiredVersion(request.getVersion());
        Instant requestedDeadline = parseDeadline(request.getDeadline(), request.isDeadlineSet());
        return transactionTemplate.execute(status -> {
            requireActiveVerifiedAccount(actorId);
            JobPost initial = repository.findById(jobId).orElseThrow(() -> JobException.notFound("Job post '" + jobId + "' not found."));
            JobRepository.Company company = repository.lockCompany(initial.companyId())
                    .orElseThrow(() -> JobException.notFound("Company '" + initial.companyId() + "' not found."));
            JobPost current = repository.lockById(jobId).orElseThrow(() -> JobException.notFound("Job post '" + jobId + "' not found."));
            JobRepository.Membership membership = repository.findMembership(current.companyId(), actorId, true).orElse(null);
            assertCanManage(company, membership);
            requireAvailableOwner(company.id(), "Cannot publish job for a company without an available active owner.");
            if (current.version() != version) throw versionConflict(version, current.version());
            if ("CLOSED".equals(current.status())) {
                throw JobException.conflict("Cannot publish a closed job. Closed jobs cannot be modified or reopened.");
            }
            Instant now = Instant.now();
            Instant effectiveDeadline = request.isDeadlineSet() ? requestedDeadline : current.deadline();
            JobPost normalized = normalizeStoredText(current);
            JobRules.validatePublish(normalized, effectiveDeadline, now);
            UpdateValues values = new UpdateValues(normalized.title(), true, normalized.description(), true,
                    normalized.location(), true, null, false, null, false, null, false, null, false,
                    null, false, null, false, effectiveDeadline, true, "PUBLISHED", now, null, null);
            JobPost updated = repository.update(jobId, version, values);
            appendEvent(jobId, current.companyId(), "job.published", updated.version(), now,
                    Map.of("jobId", jobId, "companyId", current.companyId(), "publishedAt", now.toString()));
            return updated;
        });
    }

    public JobPost closeJob(UUID actorId, UUID jobId, JobMutationRequest request) {
        validateAllowedFields(request, Set.of("version", "reason"));
        int version = requiredVersion(request.getVersion());
        String reason = JobRules.normalize(request.getReason());
        JobRules.validateCloseReason(reason);
        return transactionTemplate.execute(status -> {
            requireActiveVerifiedAccount(actorId);
            JobPost initial = repository.findById(jobId).orElseThrow(() -> JobException.notFound("Job post '" + jobId + "' not found."));
            JobRepository.Company company = repository.lockCompany(initial.companyId())
                    .orElseThrow(() -> JobException.notFound("Company '" + initial.companyId() + "' not found."));
            JobPost current = repository.lockById(jobId).orElseThrow(() -> JobException.notFound("Job post '" + jobId + "' not found."));
            JobRepository.Membership membership = repository.findMembership(current.companyId(), actorId, true).orElse(null);
            assertCanManage(company, membership);
            requireAvailableOwner(company.id(), "Cannot manage jobs for a company without an available active owner.");
            if (current.version() != version) throw versionConflict(version, current.version());
            if ("CLOSED".equals(current.status())) {
                throw JobException.conflict("Job is already closed. Closed jobs cannot be closed again or reopened.");
            }
            Instant now = Instant.now();
            UpdateValues values = new UpdateValues(null, false, null, false, null, false, null, false,
                    null, false, null, false, null, false, null, false, null, false, null, false,
                    "CLOSED", null, now, reason);
            JobPost updated = repository.update(jobId, version, values);
            appendEvent(jobId, current.companyId(), "job.closed", updated.version(), now,
                    Map.of("jobId", jobId, "companyId", current.companyId(), "reason", reason));
            return updated;
        });
    }

    private JobRepository.Company requireCompanyReadAccess(UUID actorId, UUID companyId) {
        JobRepository.Company company = repository.findCompany(companyId)
                .orElseThrow(() -> JobException.notFound("Company '" + companyId + "' not found."));
        JobRepository.Membership membership = repository.findMembership(companyId, actorId, false).orElse(null);
        if (membership == null || !membership.active()) throw JobException.notFound("Company not found");
        if (!Set.of("OWNER", "RECRUITER").contains(membership.role())) {
            throw JobException.forbidden("You are not authorized to view internal company jobs.");
        }
        return company;
    }

    private void requireActiveVerifiedAccount(UUID actorId) {
        if (!repository.lockActiveVerifiedAccount(actorId)) {
            throw JobException.forbidden("Account must be active and verified");
        }
    }

    private void assertCanManage(JobRepository.Company company, JobRepository.Membership membership) {
        if (membership == null || !membership.active()) throw JobException.notFound("Company not found");
        if (!Set.of("OWNER", "RECRUITER").contains(membership.role())) {
            throw JobException.forbidden("Only OWNER or RECRUITER can manage job posts for this company.");
        }
        if (!"APPROVED".equals(company.approvalStatus())) {
            throw JobException.forbidden("Company is not approved (current status: " + company.approvalStatus() + "). Operational recruiting is not permitted.");
        }
    }

    private void requireAvailableOwner(UUID companyId, String message) {
        if (repository.countAvailableOwners(companyId) < 1) throw JobException.conflict(message);
    }

    private void assertActiveSkills(List<UUID> skillIds) {
        if (skillIds.isEmpty()) return;
        Set<UUID> found = new LinkedHashSet<>(repository.findActiveSkillIds(skillIds));
        List<UUID> invalid = skillIds.stream().filter(id -> !found.contains(id)).toList();
        if (!invalid.isEmpty()) {
            throw new JobException(400, "VALIDATION_FAILED", "Skills not found or not active: "
                    + String.join(", ", invalid.stream().map(UUID::toString).toList()),
                    Map.of("skillIds", List.of("Contains invalid or inactive skill IDs")));
        }
    }

    private void appendEvent(UUID jobId, UUID companyId, String eventType, int version, Instant now, Map<String, Object> payload) {
        try {
            repository.appendEvent(UUID.randomUUID(), jobId, eventType, 1, version, now, objectMapper.writeValueAsString(payload));
        } catch (Exception exception) {
            throw new IllegalStateException("Unable to serialize job event", exception);
        }
    }

    private NormalizedFields normalizedFields(JobMutationRequest request) {
        String title = JobRules.normalize(request.getTitle());
        String description = JobRules.normalize(request.getDescription());
        String location = JobRules.normalize(request.getLocation());
        String jobType = request.getJobType();
        String workplaceMode = request.getWorkplaceMode();
        BigDecimal salaryMin = request.getSalaryMin();
        BigDecimal salaryMax = request.getSalaryMax();
        String currency = JobRules.normalize(request.getCurrency());
        JobMutationRequest.SalaryRequest nested = request.getSalary();
        if (nested != null) {
            if (!request.isSalaryMinSet() && nested.isMinSet()) salaryMin = nested.getMin();
            if (!request.isSalaryMaxSet() && nested.isMaxSet()) salaryMax = nested.getMax();
            if (!request.isCurrencySet() && nested.isCurrencySet()) currency = JobRules.normalize(nested.getCurrency());
        }
        return new NormalizedFields(title, description, location, jobType, workplaceMode, salaryMin, salaryMax, currency);
    }

    private void validateNonNullableFields(JobMutationRequest request) {
        if (request.isTitleSet() && request.getTitle() == null) invalidNull("title");
        if (request.isDescriptionSet() && request.getDescription() == null) invalidNull("description");
        if (request.isLocationSet() && request.getLocation() == null) invalidNull("location");
        if (request.isHeadcountSet() && request.getHeadcount() == null) invalidNull("headcount");
        if (request.isJobTypeSet() && request.getJobType() == null) invalidNull("jobType");
        if (request.isWorkplaceModeSet() && request.getWorkplaceMode() == null) invalidNull("workplaceMode");
        if (request.isDeadlineSet() && request.getDeadline() == null) invalidNull("deadline");
    }

    private void validateAllowedFields(JobMutationRequest request, Set<String> allowed) {
        for (String field : request.suppliedProperties()) {
            if (!allowed.contains(field)) {
                throw JobException.validation("Validation failed", field, field + " should not exist");
            }
        }
    }

    private void validateBodyFields(JobMutationRequest request) {
        validateNonNullableFields(request);
        validateStringLength(request.getTitle(), request.isTitleSet(), 150, "title");
        validateStringLength(request.getDescription(), request.isDescriptionSet(), 10_000, "description");
        validateStringLength(request.getLocation(), request.isLocationSet(), 255, "location");
        validateStringLength(request.getCurrency(), request.isCurrencySet(), 10, "currency");
        if (request.isHeadcountSet() && (request.getHeadcount() < 1 || request.getHeadcount() > 100)) {
            throw JobException.validation("Validation failed", "headcount", "headcount must be between 1 and 100");
        }
        if (request.isJobTypeSet() && !JOB_TYPES.contains(request.getJobType())) {
            throw JobException.validation("Validation failed", "jobType", "jobType is invalid");
        }
        if (request.isWorkplaceModeSet() && !WORKPLACE_MODES.contains(request.getWorkplaceMode())) {
            throw JobException.validation("Validation failed", "workplaceMode", "workplaceMode is invalid");
        }
        validateMoney(request.getSalaryMin(), "salaryMin");
        validateMoney(request.getSalaryMax(), "salaryMax");
        if (request.getSalary() != null) {
            if (!request.getSalary().unknownProperties().isEmpty()) {
                String field = "salary." + request.getSalary().unknownProperties().keySet().iterator().next();
                throw JobException.validation("Validation failed", field, field + " should not exist");
            }
            validateMoney(request.getSalary().getMin(), "salary.min");
            validateMoney(request.getSalary().getMax(), "salary.max");
            if (request.getSalary().getCurrency() != null
                    && request.getSalary().getCurrency().codePointCount(0, request.getSalary().getCurrency().length()) > 10) {
                throw JobException.validation("Validation failed", "salary.currency", "currency is too long");
            }
        }
        if (request.isVersionSet() && request.getVersion() != null && request.getVersion() < 0) {
            throw JobException.validation("Validation failed", "version", "version must not be less than 0");
        }
        if (request.isSkillIdsSet()) {
            List<UUID> skillIds = parseBodySkillIds(request.getSkillIds());
            JobRules.validateSkillIds(skillIds);
        }
    }

    private void validateStringLength(String value, boolean set, int max, String field) {
        if (!set || value == null) return;
        String normalized = JobRules.normalize(value);
        if (normalized.codePointCount(0, normalized.length()) > max) {
            throw JobException.validation("Validation failed", field, field + " is too long");
        }
    }

    private void invalidNull(String field) {
        throw JobException.validation("Validation failed", field, field + " must not be null");
    }

    private int requiredVersion(Integer version) {
        if (version == null || version < 0) throw JobException.validation("Validation failed", "version", "version must be a non-negative integer");
        return version;
    }

    private JobException versionConflict(int expected, int current) {
        return JobException.conflict("Job version conflict. Expected version " + expected + ", but current version is " + current + ".");
    }

    private Instant parseDeadline(String value, boolean set) {
        if (!set || value == null) return null;
        try {
            return OffsetDateTime.parse(value).toInstant();
        } catch (RuntimeException exception) {
            throw JobException.validation("Validation failed", "deadline", "Deadline must be a valid ISO8601 date with timezone");
        }
    }

    private UUID parseUuidV4(String value, String field) {
        try {
            UUID uuid = UUID.fromString(value);
            if (uuid.version() != 4) throw new IllegalArgumentException();
            return uuid;
        } catch (RuntimeException exception) {
            throw JobException.validation("Validation failed", field, field + " must be a UUID version 4");
        }
    }

    private List<UUID> parseBodySkillIds(List<String> values) {
        if (values == null) throw JobException.validation("Validation failed", "skillIds", "skillIds must be an array");
        List<UUID> ids = values.stream().map(value -> parseUuidV4(value, "skillIds")).toList();
        return ids;
    }

    private List<UUID> querySkillIds(List<String> rawValues) {
        if (rawValues == null) return List.of();
        List<String> values = rawValues.stream().filter(value -> value != null)
                .flatMap(value -> Arrays.stream(value.split(",", -1))).map(String::strip).toList();
        if (values.size() > 50) throw JobException.validation("Validation failed", "skillIds", "skillIds must contain no more than 50 values");
        List<UUID> ids = values.stream().map(value -> parseUuidV4(value, "skillIds")).toList();
        if (ids.stream().distinct().count() != ids.size()) throw JobException.validation("Validation failed", "skillIds", "skillIds values must be unique");
        return ids;
    }

    private String normalizeQuery(String value, int max, String field) {
        if (value == null) return null;
        String normalized = JobRules.normalize(value);
        if (normalized.codePointCount(0, normalized.length()) > max) {
            throw JobException.validation("Validation failed", field, field + " is too long");
        }
        return normalized;
    }

    private String validateQueryEnum(String value, Set<String> allowed, String field) {
        if (value == null) return null;
        if (!allowed.contains(value)) throw JobException.validation("Validation failed", field, field + " is invalid");
        return value;
    }

    private void validateQueryMoney(BigDecimal value, String field) {
        if (value.signum() < 0 || value.stripTrailingZeros().scale() > 2) throw JobException.validation("Validation failed", field, field + " must be a non-negative number with at most 2 decimal places");
    }

    private void validateMoney(BigDecimal value, String field) {
        if (value == null) return;
        if (value.signum() < 0 || value.stripTrailingZeros().scale() > 2 || value.compareTo(new BigDecimal("9999999999999.99")) > 0) {
            throw JobException.validation("Validation failed", field, field + " is out of range");
        }
    }

    private JobPost normalizeStoredText(JobPost job) {
        return new JobPost(job.id(), job.companyId(), job.companyName(), job.createdBy(), JobRules.normalize(job.title()),
                JobRules.normalize(job.description()), JobRules.normalize(job.location()), job.headcount(), job.jobType(),
                job.workplaceMode(), job.salaryMin(), job.salaryMax(), job.currency(), job.deadline(), job.status(),
                job.publishedAt(), job.closedAt(), job.closeReason(), job.version(), job.createdAt(), job.updatedAt(), job.skills());
    }

    private List<String> expandLocationVariants(String rawLocation) {
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String item : rawLocation.split(",")) {
            String trimmed = item.strip();
            if (trimmed.isEmpty()) continue;
            result.add(trimmed);
            String unaccented = removeDiacritics(trimmed);
            if (!unaccented.isEmpty()) result.add(unaccented);
            for (Map.Entry<String, List<String>> entry : LOCATION_ALIASES.entrySet()) {
                String canonical = entry.getKey();
                boolean matchesCanonical = trimmed.equalsIgnoreCase(canonical)
                        || unaccented.equals(removeDiacritics(canonical));
                boolean matchesAlias = entry.getValue().stream().anyMatch(alias ->
                        alias.equalsIgnoreCase(trimmed) || removeDiacritics(alias).equals(unaccented));
                if (matchesCanonical || matchesAlias) {
                    result.add(canonical);
                    result.add(removeDiacritics(canonical));
                    result.addAll(entry.getValue());
                }
            }
        }
        return result.stream().filter(value -> !value.isEmpty()).toList();
    }

    private String removeDiacritics(String input) {
        return Normalizer.normalize(input, Normalizer.Form.NFD).replaceAll("[\\u0300-\\u036f]", "")
                .replace('đ', 'd').replace('Đ', 'D').toLowerCase(Locale.ROOT).strip();
    }

    private record NormalizedFields(String title, String description, String location, String jobType,
            String workplaceMode, BigDecimal salaryMin, BigDecimal salaryMax, String currency) {
    }
}
