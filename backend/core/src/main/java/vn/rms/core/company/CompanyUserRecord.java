package vn.rms.core.company;

import java.time.Instant;
import java.util.UUID;

public record CompanyUserRecord(UUID id, String email, String fullName, String status, Instant emailVerifiedAt) {
}
