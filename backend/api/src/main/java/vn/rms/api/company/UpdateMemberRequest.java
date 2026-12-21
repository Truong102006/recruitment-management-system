package vn.rms.api.company;

import com.fasterxml.jackson.annotation.JsonSetter;
import java.util.List;

public class UpdateMemberRequest {
    private String role;
    private List<String> permissions;
    private Boolean active;
    private Integer version;
    private Integer companyVersion;
    private boolean roleSpecified;
    private boolean permissionsSpecified;
    private boolean activeSpecified;

    public String getRole() { return role; }
    @JsonSetter("role") public void setRole(String role) { this.roleSpecified = true; this.role = role; }
    public List<String> getPermissions() { return permissions; }
    @JsonSetter("permissions") public void setPermissions(List<String> permissions) { this.permissionsSpecified = true; this.permissions = permissions; }
    public Boolean getActive() { return active; }
    @JsonSetter("active") public void setActive(Boolean active) { this.activeSpecified = true; this.active = active; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Integer getCompanyVersion() { return companyVersion; }
    public void setCompanyVersion(Integer companyVersion) { this.companyVersion = companyVersion; }
    public boolean isRoleSpecified() { return roleSpecified; }
    public boolean isPermissionsSpecified() { return permissionsSpecified; }
    public boolean isActiveSpecified() { return activeSpecified; }
}
