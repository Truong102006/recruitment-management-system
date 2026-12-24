package vn.rms.core.jobs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JobRepository {
    boolean lockActiveVerifiedAccount(UUID userId);

    Optional<Company> findCompany(UUID companyId);

    Optional<Company> lockCompany(UUID companyId);

    Optional<Membership> findMembership(UUID companyId, UUID userId, boolean lock);

    long countAvailableOwners(UUID companyId);

    Optional<JobPost> findById(UUID jobId);

    Optional<JobPost> lockById(UUID jobId);

    JobPage<JobPost> listCompanyJobs(UUID companyId, int page, int pageSize);

    JobPage<JobPost> searchPublicJobs(JobSearchCriteria criteria, Instant referenceTime);

    Optional<JobPost> findPublicJob(UUID jobId, Instant referenceTime);

    JobPost create(UUID companyId, UUID createdBy, CreateValues values);

    JobPost update(UUID jobId, int expectedVersion, UpdateValues values);

    JobPost replaceSkills(UUID jobId, List<UUID> skillIds);

    List<UUID> findActiveSkillIds(List<UUID> skillIds);

    void appendEvent(UUID eventId, UUID aggregateId, String eventType, int schemaVersion,
            int aggregateVersion, Instant occurredAt, String jsonPayload);

    record Company(UUID id, String name, String approvalStatus) {
    }

    record Membership(String role, boolean active) {
    }

    record CreateValues(String title, String description, String location, Integer headcount,
            String jobType, String workplaceMode, BigDecimal salaryMin, BigDecimal salaryMax,
            String currency, Instant deadline) {
    }

    record UpdateValues(String title, boolean titleSet, String description, boolean descriptionSet,
            String location, boolean locationSet, Integer headcount, boolean headcountSet,
            String jobType, boolean jobTypeSet, String workplaceMode, boolean workplaceModeSet,
            BigDecimal salaryMin, boolean salaryMinSet, BigDecimal salaryMax, boolean salaryMaxSet,
            String currency, boolean currencySet, Instant deadline, boolean deadlineSet,
            String status, Instant publishedAt, Instant closedAt, String closeReason) {
    }
}
