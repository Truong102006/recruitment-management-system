package vn.rms.worker;

import org.springframework.stereotype.Component;

@Component
public class CvScanRetryJob {
    private final JdbcCvWorkerRepository repository;
    private final CvEventConsumer consumer;
    private final WorkerProperties properties;

    public CvScanRetryJob(JdbcCvWorkerRepository repository, CvEventConsumer consumer,
            WorkerProperties properties) {
        this.repository = repository;
        this.consumer = consumer;
        this.properties = properties;
    }

    public int runOnce() {
        var due = repository.findDueScans(properties.getOutboxBatchSize());
        for (var cvId : due) {
            consumer.scan(cvId);
        }
        return due.size();
    }
}
