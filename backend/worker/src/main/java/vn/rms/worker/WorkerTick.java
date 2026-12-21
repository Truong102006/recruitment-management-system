package vn.rms.worker;

import org.springframework.stereotype.Component;

@Component
public class WorkerTick {
    private final OutboxDispatcher outboxDispatcher;
    private final EmailDeliveryJob emailDeliveryJob;
    private final ExpireProposalsJob expireProposalsJob;
    private final ReservationReconciliation reservationReconciliation;
    private final CvScanRetryJob cvScanRetryJob;

    public WorkerTick(OutboxDispatcher outboxDispatcher, EmailDeliveryJob emailDeliveryJob,
            ExpireProposalsJob expireProposalsJob, ReservationReconciliation reservationReconciliation,
            CvScanRetryJob cvScanRetryJob) {
        this.outboxDispatcher = outboxDispatcher;
        this.emailDeliveryJob = emailDeliveryJob;
        this.expireProposalsJob = expireProposalsJob;
        this.reservationReconciliation = reservationReconciliation;
        this.cvScanRetryJob = cvScanRetryJob;
    }

    public void runOnce() {
        outboxDispatcher.runOnce();
        emailDeliveryJob.runOnce();
        expireProposalsJob.runOnce();
        reservationReconciliation.reconcile();
        cvScanRetryJob.runOnce();
    }
}
