package vn.rms.api.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ReviewCvChangeRequest(
        @NotNull(message = "applicationVersion is required") @Min(value = 0, message = "applicationVersion must be non-negative") Integer applicationVersion,
        @NotNull(message = "requestVersion is required") @Min(value = 0, message = "requestVersion must be non-negative") Integer requestVersion,
        @Size(max = 3000, message = "reason is too long") String reason) {
}
