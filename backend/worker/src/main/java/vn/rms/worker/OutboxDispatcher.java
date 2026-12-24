package vn.rms.worker;

import java.time.Instant;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
public class OutboxDispatcher {
    private static final Logger LOGGER = LoggerFactory.getLogger(OutboxDispatcher.class);
    private final JdbcWorkerRepository repository;
    private final EventConsumerRegistry consumerRegistry;
    private final TransactionTemplate transactions;
    private final WorkerProperties properties;

    public OutboxDispatcher(JdbcWorkerRepository repository, EventConsumerRegistry consumerRegistry,
            TransactionTemplate transactions, WorkerProperties properties) {
        this.repository = repository;
        this.consumerRegistry = consumerRegistry;
        this.transactions = transactions;
        this.properties = properties;
    }

    public int runOnce() {
        OutboxClaim claim = transactions.execute(status -> repository.claimOutbox(
                properties.getOutboxBatchSize(), properties.getLeaseDuration()));
        if (claim == null || claim.events().isEmpty()) {
            return 0;
        }

        int processed = 0;
        try (WorkerLeaseHeartbeat ignored = new WorkerLeaseHeartbeat("outbox", properties.getHeartbeatInterval(),
                () -> repository.renewOutboxLease(claim.leaseToken(), properties.getLeaseDuration()))) {
            for (OutboxEventRecord event : claim.events()) {
                try {
                    Boolean acknowledged = isCvEvent(event)
                            ? processCvEvent(event, claim.leaseToken())
                            : transactions.execute(status -> {
                                if (!repository.lockOutboxEvent(event, claim.leaseToken())) {
                                    return false;
                                }
                                consumerRegistry.consume(event);
                                if (!repository.markOutboxDone(event.id(), claim.leaseToken())) {
                                    throw new IllegalStateException("Outbox lease was lost before acknowledgement");
                                }
                                return true;
                            });
                    if (Boolean.TRUE.equals(acknowledged)) {
                        processed++;
                    }
                } catch (RuntimeException exception) {
                    recordFailure(event, claim.leaseToken(), exception);
                }
            }
        }
        return processed;
    }

    private Boolean processCvEvent(OutboxEventRecord event, UUID leaseToken) {
        Boolean ownsLease = transactions.execute(status -> repository.lockOutboxEvent(event, leaseToken));
        if (!Boolean.TRUE.equals(ownsLease)) {
            return false;
        }
        // CV storage/scanner work can take seconds and must not hold an outbox DB transaction open.
        consumerRegistry.consume(event);
        return transactions.execute(status -> {
            if (!repository.markOutboxDone(event.id(), leaseToken)) {
                throw new IllegalStateException("Outbox lease was lost before acknowledgement");
            }
            return true;
        });
    }

    private static boolean isCvEvent(OutboxEventRecord event) {
        return "cv.scan_requested".equals(event.eventType()) || "cv.delete_requested".equals(event.eventType());
    }

    private void recordFailure(OutboxEventRecord event, UUID leaseToken, RuntimeException exception) {
        String errorCode = safeErrorCode(exception);
        LOGGER.warn("Outbox event {} failed with {}", event.id(), errorCode);
        Instant nextRetry = DeliveryRetryRules.nextRetryAt(event.attemptCount(), Instant.now());
        transactions.executeWithoutResult(status -> {
            if (nextRetry == null) {
                repository.failOutbox(event.id(), leaseToken, errorCode);
            } else {
                repository.retryOutbox(event.id(), leaseToken, nextRetry, errorCode);
            }
        });
    }

    static String safeErrorCode(Throwable exception) {
        String name = exception.getClass().getSimpleName();
        if (name.isBlank()) {
            return "PROCESSING_FAILED";
        }
        return name.length() > 80 ? name.substring(0, 80) : name;
    }
}
