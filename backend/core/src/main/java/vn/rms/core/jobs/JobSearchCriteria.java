package vn.rms.core.jobs;

import java.math.BigDecimal;
import java.util.List;

public record JobSearchCriteria(
        int page,
        int pageSize,
        String query,
        List<String> locationVariants,
        String jobType,
        String workplaceMode,
        List<String> skillIds,
        String skillMatchMode,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String currency,
        String sortBy,
        String sortOrder) {
    public JobSearchCriteria {
        locationVariants = locationVariants == null ? List.of() : List.copyOf(locationVariants);
        skillIds = skillIds == null ? List.of() : List.copyOf(skillIds);
    }
}
