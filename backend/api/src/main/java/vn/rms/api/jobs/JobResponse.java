package vn.rms.api.jobs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import vn.rms.core.jobs.JobPost;

public final class JobResponse {
    private JobResponse() {
    }

    public static Summary summary(JobPost job, Instant now) {
        boolean pastDeadline = job.deadline() != null && !job.deadline().isAfter(now);
        return new Summary(job.id(), job.companyId(), job.companyName(), job.title() == null ? "" : job.title(),
                job.location(), job.jobType(), job.workplaceMode(), job.salaryMin(), job.salaryMax(), job.currency(),
                job.deadline(), job.status(), job.skills().stream().map(skill -> skill.id()).toList(),
                job.skills().stream().map(SkillResponse::from).toList(), job.version(), job.createdAt(),
                job.publishedAt(), job.closedAt(), job.closeReason(), "CLOSED".equals(job.status()) || pastDeadline,
                "PUBLISHED".equals(job.status()) && !pastDeadline);
    }

    public static Detail detail(JobPost job, Instant now) {
        Summary summary = summary(job, now);
        return new Detail(summary.id(), summary.companyId(), summary.companyName(), summary.title(), summary.location(),
                summary.jobType(), summary.workplaceMode(), summary.salaryMin(), summary.salaryMax(), summary.currency(),
                summary.deadline(), summary.status(), summary.skillIds(), summary.skills(), summary.version(),
                summary.createdAt(), summary.publishedAt(), summary.closedAt(), summary.closeReason(), summary.isClosed(),
                summary.acceptingApplications(), job.description(), job.headcount(), job.createdBy(), job.updatedAt());
    }

    public record Summary(
            UUID id,
            UUID companyId,
            String companyName,
            String title,
            String location,
            String jobType,
            String workplaceMode,
            BigDecimal salaryMin,
            BigDecimal salaryMax,
            String currency,
            Instant deadline,
            String status,
            List<UUID> skillIds,
            List<SkillResponse> skills,
            Integer version,
            Instant createdAt,
            Instant publishedAt,
            Instant closedAt,
            String closeReason,
            boolean isClosed,
            boolean acceptingApplications) {
    }

    public record Detail(
            UUID id,
            UUID companyId,
            String companyName,
            String title,
            String location,
            String jobType,
            String workplaceMode,
            BigDecimal salaryMin,
            BigDecimal salaryMax,
            String currency,
            Instant deadline,
            String status,
            List<UUID> skillIds,
            List<SkillResponse> skills,
            int version,
            Instant createdAt,
            Instant publishedAt,
            Instant closedAt,
            String closeReason,
            boolean isClosed,
            boolean acceptingApplications,
            String description,
            Integer headcount,
            UUID createdBy,
            Instant updatedAt) {
    }

    public record SkillResponse(UUID id, String name, String category, boolean active) {
        static SkillResponse from(vn.rms.core.jobs.JobSkill skill) {
            return new SkillResponse(skill.id(), skill.name(), skill.category(), skill.active());
        }
    }
}
