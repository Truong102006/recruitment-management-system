package vn.rms.api.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record ReviewApplicationRequest(
        @NotBlank @Pattern(regexp = "SCREENING|SHORTLISTED", message = "status is invalid") String status,
        @NotNull(message = "version is required") @Min(value = 0, message = "version must be non-negative") Integer version) {
}
