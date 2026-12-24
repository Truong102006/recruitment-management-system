package vn.rms.api.company;

import java.util.List;

public class AddMemberRequest {
    private String email;
    private String role;
    private List<String> permissions;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public List<String> getPermissions() { return permissions; }
    public void setPermissions(List<String> permissions) { this.permissions = permissions; }
}
