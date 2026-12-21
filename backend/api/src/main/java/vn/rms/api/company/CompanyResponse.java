package vn.rms.api.company;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatterBuilder;
import java.util.UUID;
import vn.rms.core.company.CompanyRecord;

public record CompanyResponse(UUID id, String name, String taxCode, String address, String website,
        String description, String approvalStatus, String rejectionReason, int version,
        String createdAt, String updatedAt) {
    static CompanyResponse from(CompanyRecord company) {
        return new CompanyResponse(company.id(), company.name(), company.taxCode(), company.address(),
                company.website(), company.description(), company.approvalStatus(), company.rejectionReason(),
                company.version(), isoMillis(company.createdAt()), isoMillis(company.updatedAt()));
    }

    private static String isoMillis(Instant value) {
        return new DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(value.truncatedTo(ChronoUnit.MILLIS));
    }
}
