package vn.rms.core.jobs;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record JobPost(
        UUID id,
        UUID companyId,
        String companyName,
        UUID createdBy,
        String title,
        String description,
        String location,
        Integer headcount,
        String jobType,
        String workplaceMode,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String currency,
        Instant deadline,
        String status,
        Instant publishedAt,
        Instant closedAt,
        String closeReason,
        int version,
        Instant createdAt,
        Instant updatedAt,
        List<JobSkill> skills) {

    public JobPost {
        skills = skills == null ? List.of() : List.copyOf(skills);
    }
}
