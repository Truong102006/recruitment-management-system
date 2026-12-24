package vn.rms.worker;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.IntSupplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

final class WorkerLeaseHeartbeat implements AutoCloseable {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkerLeaseHeartbeat.class);
    private final ScheduledExecutorService scheduler;

    WorkerLeaseHeartbeat(String name, Duration interval, IntSupplier renew) {
        this.scheduler = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, name + "-lease-heartbeat");
            thread.setDaemon(true);
            return thread;
        });
        long intervalMillis = Math.max(1L, interval.toMillis());
        scheduler.scheduleAtFixedRate(() -> {
            try {
                renew.getAsInt();
            } catch (RuntimeException exception) {
                LOGGER.warn("{} lease heartbeat failed with {}", name, exception.getClass().getSimpleName());
            }
        }, intervalMillis, intervalMillis, TimeUnit.MILLISECONDS);
    }

    @Override
    public void close() {
        scheduler.shutdownNow();
        try {
            scheduler.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
