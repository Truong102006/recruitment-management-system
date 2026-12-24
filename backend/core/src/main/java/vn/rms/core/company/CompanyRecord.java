package vn.rms.core.company;

import java.time.Instant;
import java.util.UUID;

public record CompanyRecord(
        UUID id,
        String name,
        String taxCode,
        String address,
        String website,
        String description,
        String approvalStatus,
        String rejectionReason,
        UUID createdBy,
        int version,
        Instant createdAt,
        Instant updatedAt) {
}
