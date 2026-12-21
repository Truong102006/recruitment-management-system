package vn.rms.worker;

import java.util.List;
import java.util.UUID;

public record OutboxClaim(UUID leaseToken, List<OutboxEventRecord> events) {
}
