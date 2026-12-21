package vn.rms.api.identity;

import jakarta.validation.constraints.NotEmpty;

public record TokenRequest(@NotEmpty String token) {
}
