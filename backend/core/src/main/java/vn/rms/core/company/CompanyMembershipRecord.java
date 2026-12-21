package vn.rms.core.company;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record CompanyMembershipRecord(
        UUID companyId,
        UUID userId,
        String role,
        List<String> permissions,
        boolean active,
        int version,
        Instant joinedAt,
        String email,
        String fullName,
        String accountStatus,
        Instant emailVerifiedAt) {
}
