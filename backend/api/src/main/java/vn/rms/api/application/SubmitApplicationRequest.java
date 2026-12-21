package vn.rms.api.application;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmitApplicationRequest(
        @NotBlank(message = "cvId must be a UUID version 4")
        @Size(max = 36, message = "cvId must be a UUID version 4") String cvId,
        @Size(max = 3000, message = "coverLetter is too long") String coverLetter) {
}
