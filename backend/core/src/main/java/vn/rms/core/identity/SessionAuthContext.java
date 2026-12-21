package vn.rms.core.identity;

public record SessionAuthContext(AuthenticatedSession session, String csrfToken) {
}
