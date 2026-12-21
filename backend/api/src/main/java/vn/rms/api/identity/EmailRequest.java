package vn.rms.api.identity;

import jakarta.validation.constraints.NotNull;

public record EmailRequest(@NotNull String email) {
}
