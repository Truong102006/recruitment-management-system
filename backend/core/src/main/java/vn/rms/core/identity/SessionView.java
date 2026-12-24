package vn.rms.core.identity;

public record SessionView(
        String userId,
        String email,
        String fullName,
        java.util.List<String> roles,
        String status,
        String csrfToken) {
}
