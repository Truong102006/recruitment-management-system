package vn.rms.api.identity;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ResetPasswordRequest(@NotNull String token, @NotEmpty String newPassword) {
}
