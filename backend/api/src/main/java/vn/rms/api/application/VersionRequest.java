package vn.rms.api.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record VersionRequest(
        @NotNull(message = "version is required") @Min(value = 0, message = "version must be non-negative") Integer version) {
}
