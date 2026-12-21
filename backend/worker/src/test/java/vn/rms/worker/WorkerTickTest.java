package vn.rms.worker;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

class WorkerTickTest {
    @Test
    void runsJobsSequentiallyInNestOrder() {
        OutboxDispatcher outbox = mock(OutboxDispatcher.class);
        EmailDeliveryJob email = mock(EmailDeliveryJob.class);
        ExpireProposalsJob expire = mock(ExpireProposalsJob.class);
        ReservationReconciliation reconciliation = mock(ReservationReconciliation.class);
        CvScanRetryJob cvRetry = mock(CvScanRetryJob.class);

        new WorkerTick(outbox, email, expire, reconciliation, cvRetry).runOnce();

        InOrder order = inOrder(outbox, email, expire, reconciliation, cvRetry);
        order.verify(outbox).runOnce();
        order.verify(email).runOnce();
        order.verify(expire).runOnce();
        order.verify(reconciliation).reconcile();
        order.verify(cvRetry).runOnce();
    }
}
