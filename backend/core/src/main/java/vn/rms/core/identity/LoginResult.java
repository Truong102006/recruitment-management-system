package vn.rms.core.identity;

public record LoginResult(UserAuthRecord user, String sessionToken, String csrfToken) {
}
