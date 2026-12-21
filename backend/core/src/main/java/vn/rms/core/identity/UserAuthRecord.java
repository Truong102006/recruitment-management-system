package vn.rms.core.identity;

import java.util.List;
import java.util.UUID;

public record UserAuthRecord(
        UUID id,
        String email,
        String passwordHash,
        String fullName,
        String status,
        String lockedReason,
        List<String> roles) {
}
