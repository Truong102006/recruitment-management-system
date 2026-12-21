package vn.rms.api.jobs;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonAnySetter;

public class JobMutationRequest {
    private String companyId;
    private Integer version;
    private String title;
    private String description;
    private String location;
    private Integer headcount;
    private String jobType;
    private String workplaceMode;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String currency;
    private SalaryRequest salary;
    private String deadline;
    private List<String> skillIds;
    private String reason;
    private boolean titleSet;
    private boolean descriptionSet;
    private boolean locationSet;
    private boolean headcountSet;
    private boolean jobTypeSet;
    private boolean workplaceModeSet;
    private boolean salaryMinSet;
    private boolean salaryMaxSet;
    private boolean currencySet;
    private boolean deadlineSet;
    private boolean skillIdsSet;
    private boolean companyIdSet;
    private boolean versionSet;
    private boolean salarySet;
    private boolean reasonSet;
    private final Map<String, Object> unknownProperties = new LinkedHashMap<>();

    public String getCompanyId() { return companyId; }
    public void setCompanyId(String companyId) { this.companyId = companyId; this.companyIdSet = true; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; this.versionSet = true; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; this.titleSet = true; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; this.descriptionSet = true; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; this.locationSet = true; }
    public Integer getHeadcount() { return headcount; }
    public void setHeadcount(Integer headcount) { this.headcount = headcount; this.headcountSet = true; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; this.jobTypeSet = true; }
    public String getWorkplaceMode() { return workplaceMode; }
    public void setWorkplaceMode(String workplaceMode) { this.workplaceMode = workplaceMode; this.workplaceModeSet = true; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public void setSalaryMin(BigDecimal salaryMin) { this.salaryMin = salaryMin; this.salaryMinSet = true; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public void setSalaryMax(BigDecimal salaryMax) { this.salaryMax = salaryMax; this.salaryMaxSet = true; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; this.currencySet = true; }
    public SalaryRequest getSalary() { return salary; }
    public void setSalary(SalaryRequest salary) { this.salary = salary; this.salarySet = true; }
    public String getDeadline() { return deadline; }
    public void setDeadline(String deadline) { this.deadline = deadline; this.deadlineSet = true; }
    public List<String> getSkillIds() { return skillIds; }
    public void setSkillIds(List<String> skillIds) { this.skillIds = skillIds; this.skillIdsSet = true; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; this.reasonSet = true; }
    public boolean isTitleSet() { return titleSet; }
    public boolean isDescriptionSet() { return descriptionSet; }
    public boolean isLocationSet() { return locationSet; }
    public boolean isHeadcountSet() { return headcountSet; }
    public boolean isJobTypeSet() { return jobTypeSet; }
    public boolean isWorkplaceModeSet() { return workplaceModeSet; }
    public boolean isSalaryMinSet() { return salaryMinSet; }
    public boolean isSalaryMaxSet() { return salaryMaxSet; }
    public boolean isCurrencySet() { return currencySet; }
    public boolean isDeadlineSet() { return deadlineSet; }
    public boolean isSkillIdsSet() { return skillIdsSet; }
    public boolean isCompanyIdSet() { return companyIdSet; }
    public boolean isVersionSet() { return versionSet; }
    public boolean isSalarySet() { return salarySet; }
    public boolean isReasonSet() { return reasonSet; }
    public Map<String, Object> unknownProperties() { return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(unknownProperties)); }

    public java.util.Set<String> suppliedProperties() {
        java.util.LinkedHashSet<String> supplied = new java.util.LinkedHashSet<>(unknownProperties.keySet());
        if (companyIdSet) supplied.add("companyId");
        if (versionSet) supplied.add("version");
        if (titleSet) supplied.add("title");
        if (descriptionSet) supplied.add("description");
        if (locationSet) supplied.add("location");
        if (headcountSet) supplied.add("headcount");
        if (jobTypeSet) supplied.add("jobType");
        if (workplaceModeSet) supplied.add("workplaceMode");
        if (salaryMinSet) supplied.add("salaryMin");
        if (salaryMaxSet) supplied.add("salaryMax");
        if (currencySet) supplied.add("currency");
        if (salarySet) supplied.add("salary");
        if (deadlineSet) supplied.add("deadline");
        if (skillIdsSet) supplied.add("skillIds");
        if (reasonSet) supplied.add("reason");
        return java.util.Collections.unmodifiableSet(supplied);
    }

    @JsonAnySetter
    public void setUnknownProperty(String name, Object value) {
        unknownProperties.put(name, value);
    }

    public static class SalaryRequest {
        private BigDecimal min;
        private BigDecimal max;
        private String currency;
        private final Map<String, Object> unknownProperties = new LinkedHashMap<>();
        private boolean minSet;
        private boolean maxSet;
        private boolean currencySet;
        public BigDecimal getMin() { return min; }
        public void setMin(BigDecimal min) { this.min = min; this.minSet = true; }
        public BigDecimal getMax() { return max; }
        public void setMax(BigDecimal max) { this.max = max; this.maxSet = true; }
        public String getCurrency() { return currency; }
        public void setCurrency(String currency) { this.currency = currency; this.currencySet = true; }
        public boolean isMinSet() { return minSet; }
        public boolean isMaxSet() { return maxSet; }
        public boolean isCurrencySet() { return currencySet; }
        public Map<String, Object> unknownProperties() {
            return java.util.Collections.unmodifiableMap(new LinkedHashMap<>(unknownProperties));
        }

        @JsonAnySetter
        public void setUnknownProperty(String name, Object value) {
            unknownProperties.put(name, value);
        }
    }
}
