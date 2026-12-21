package vn.rms.worker;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class EmailDeliveryJob {
    private static final Logger LOGGER = LoggerFactory.getLogger(EmailDeliveryJob.class);
    private final JdbcWorkerRepository repository;
    private final EmailDeliverySender sender;
    private final TransactionTemplate transactions;
    private final WorkerProperties properties;

    public EmailDeliveryJob(JdbcWorkerRepository repository, EmailDeliverySender sender,
            TransactionTemplate transactions, WorkerProperties properties) {
        this.repository = repository;
        this.sender = sender;
        this.transactions = transactions;
        this.properties = properties;
    }

    public int runOnce() {
        EmailClaim claim = transactions.execute(status -> repository.claimEmailDeliveries(
                properties.getEmailBatchSize(), properties.getLeaseDuration()));
        if (claim == null || claim.deliveries().isEmpty()) {
            return 0;
        }
        int sent = 0;
        try (WorkerLeaseHeartbeat ignored = new WorkerLeaseHeartbeat("email", properties.getHeartbeatInterval(),
                () -> repository.renewEmailLease(claim.leaseToken(), properties.getLeaseDuration()))) {
            for (EmailDeliveryRecord delivery : claim.deliveries()) {
                try {
                    String messageId = sender.send(delivery);
                    Boolean acknowledged = transactions.execute(status -> repository.markEmailSent(
                            delivery.id(), claim.leaseToken(), messageId));
                    if (Boolean.TRUE.equals(acknowledged)) {
                        sent++;
                    }
                } catch (RuntimeException exception) {
                    recordFailure(delivery, claim.leaseToken(), exception);
                }
            }
        }
        return sent;
    }

    private void recordFailure(EmailDeliveryRecord delivery, UUID leaseToken, RuntimeException exception) {
        String errorCode = OutboxDispatcher.safeErrorCode(exception);
        LOGGER.warn("Email delivery {} failed with {}", delivery.id(), errorCode);
        Instant nextRetry = DeliveryRetryRules.nextRetryAt(delivery.attemptCount(), Instant.now());
        transactions.executeWithoutResult(status -> {
            if (nextRetry == null) {
                repository.failEmail(delivery.id(), leaseToken, errorCode);
            } else {
                repository.retryEmail(delivery.id(), leaseToken, nextRetry, errorCode);
            }
        });
    }
}
