package vn.rms.api.company;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.time.format.DateTimeFormatterBuilder;
import java.util.List;
import java.util.UUID;
import vn.rms.core.company.CompanyMembershipRecord;

public record CompanyMemberResponse(UUID userId, String email, String fullName, String role,
        List<String> permissions, boolean active, int version, String joinedAt) {
    static CompanyMemberResponse from(CompanyMembershipRecord member) {
        return new CompanyMemberResponse(member.userId(), member.email(), member.fullName(), member.role(),
                member.permissions(), member.active(), member.version(), isoMillis(member.joinedAt()));
    }

    private static String isoMillis(Instant value) {
        return new DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(value.truncatedTo(ChronoUnit.MILLIS));
    }
}
