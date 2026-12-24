package vn.rms.api.identity;

import java.util.List;

public record LoginResponse(String userId, String email, String fullName, List<String> roles, String status) {
}
