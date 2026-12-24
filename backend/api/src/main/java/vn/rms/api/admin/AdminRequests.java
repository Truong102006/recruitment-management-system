package vn.rms.api.admin;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AdminRequests {
    private AdminRequests() {}

    public record Mutation(
            @NotNull @Min(0) Integer version,
            @NotBlank @Size(max = 500) String reason) {}

    public record UserDecision(
            @NotNull @Min(0) Integer version,
            @NotBlank @Size(max = 500) String reason,
            @NotNull @Pattern(regexp = "ACTIVE|LOCKED") String status) {}

    public record CompanyDecision(
            @NotNull @Min(0) Integer version,
            @NotBlank @Size(max = 500) String reason,
            @NotNull @Pattern(regexp = "APPROVED|REJECTED|SUSPENDED") String status) {}

    public record RecoverOwner(
            @NotNull @Min(0) Integer companyVersion,
            @NotBlank @Size(max = 500) String reason,
            @NotNull java.util.UUID targetUserId,
            @NotNull @Min(0) Integer targetMemberVersion) {}

    public record ListQuery(
            @Min(1) Integer page,
            @Min(1) @Max(50) Integer limit,
            @Size(max = 50) String status) {
        int effectivePage() { return page == null ? 1 : page; }
        int effectiveLimit() { return limit == null ? 20 : limit; }
    }
}
