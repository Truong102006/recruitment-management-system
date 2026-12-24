package vn.rms.api.company;

public class TransferOwnerRequest {
    private String targetUserId;
    private Integer targetMemberVersion;
    private Integer companyVersion;

    public String getTargetUserId() { return targetUserId; }
    public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
    public Integer getTargetMemberVersion() { return targetMemberVersion; }
    public void setTargetMemberVersion(Integer targetMemberVersion) { this.targetMemberVersion = targetMemberVersion; }
    public Integer getCompanyVersion() { return companyVersion; }
    public void setCompanyVersion(Integer companyVersion) { this.companyVersion = companyVersion; }
}
