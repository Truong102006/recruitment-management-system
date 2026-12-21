package vn.rms.api.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ChangeCvRequest(
        @NotBlank(message = "newCvId must be a UUID version 4")
        @Size(max = 36, message = "newCvId must be a UUID version 4") String newCvId,
        @NotNull(message = "version is required") @Min(value = 0, message = "version must be non-negative") Integer version) {
}
