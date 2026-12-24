package vn.rms.worker;

import java.util.UUID;

public record EmailDeliveryRecord(
        UUID id,
        UUID eventId,
        UUID userId,
        String templateCode,
        String recipientEmail,
        int attemptCount) {
}
