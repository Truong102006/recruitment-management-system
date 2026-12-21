package vn.rms.worker;

import java.util.List;
import java.util.UUID;

public record EmailClaim(UUID leaseToken, List<EmailDeliveryRecord> deliveries) {
}
