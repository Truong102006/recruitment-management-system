package vn.rms.api.jobs;

import java.math.BigDecimal;
import java.util.List;

public class JobSearchRequest {
    private Integer page;
    private Integer pageSize;
    private String q;
    private String location;
    private String jobType;
    private String workplaceMode;
    private List<String> skillIds;
    private String skillMatchMode;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String currency;
    private String sortBy;
    private String sortOrder;

    public Integer getPage() { return page; }
    public void setPage(Integer page) { this.page = page; }
    public Integer getPageSize() { return pageSize; }
    public void setPageSize(Integer pageSize) { this.pageSize = pageSize; }
    public String getQ() { return q; }
    public void setQ(String q) { this.q = q; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public String getWorkplaceMode() { return workplaceMode; }
    public void setWorkplaceMode(String workplaceMode) { this.workplaceMode = workplaceMode; }
    public List<String> getSkillIds() { return skillIds; }
    public void setSkillIds(List<String> skillIds) { this.skillIds = skillIds; }
    public String getSkillMatchMode() { return skillMatchMode; }
    public void setSkillMatchMode(String skillMatchMode) { this.skillMatchMode = skillMatchMode; }
    public BigDecimal getSalaryMin() { return salaryMin; }
    public void setSalaryMin(BigDecimal salaryMin) { this.salaryMin = salaryMin; }
    public BigDecimal getSalaryMax() { return salaryMax; }
    public void setSalaryMax(BigDecimal salaryMax) { this.salaryMax = salaryMax; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public String getSortBy() { return sortBy; }
    public void setSortBy(String sortBy) { this.sortBy = sortBy; }
    public String getSortOrder() { return sortOrder; }
    public void setSortOrder(String sortOrder) { this.sortOrder = sortOrder; }
}
