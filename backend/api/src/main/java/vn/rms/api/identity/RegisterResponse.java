package vn.rms.api.identity;

import java.util.List;

public record RegisterResponse(String userId, String email, String fullName,
        List<String> roles, String status, boolean requiresVerification) {
}
