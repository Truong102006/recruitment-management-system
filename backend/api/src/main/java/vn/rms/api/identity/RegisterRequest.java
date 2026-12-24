package vn.rms.api.identity;

import jakarta.validation.constraints.NotNull;

public record RegisterRequest(@NotNull String email, @NotNull String password,
        @NotNull String fullName, String role) {
}
