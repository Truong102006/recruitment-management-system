package vn.rms.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

@Component
public class WorkerRunner implements SmartLifecycle {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkerRunner.class);
    private final WorkerTick workerTick;
    private final WorkerProperties properties;
    private volatile boolean running;
    private Thread workerThread;

    public WorkerRunner(WorkerTick workerTick, WorkerProperties properties) {
        this.workerTick = workerTick;
        this.properties = properties;
    }

    @Override
    public synchronized void start() {
        if (running || !properties.isEnabled()) {
            return;
        }
        running = true;
        workerThread = new Thread(this::runLoop, "rms-worker");
        workerThread.setDaemon(false);
        workerThread.start();
        LOGGER.info("RMS worker started with a {} poll interval", properties.getPollInterval());
    }

    private void runLoop() {
        while (running) {
            try {
                workerTick.runOnce();
            } catch (RuntimeException exception) {
                LOGGER.error("Worker tick failed with {}", OutboxDispatcher.safeErrorCode(exception));
            }
            if (running) {
                try {
                    Thread.sleep(properties.getPollInterval().toMillis());
                } catch (InterruptedException exception) {
                    if (running) {
                        Thread.currentThread().interrupt();
                    }
                    break;
                }
            }
        }
    }

    @Override
    public synchronized void stop() {
        stop(() -> { });
    }

    @Override
    public synchronized void stop(Runnable callback) {
        running = false;
        Thread current = workerThread;
        if (current != null && current != Thread.currentThread()) {
            try {
                current.join(Math.max(5_000L, properties.getLeaseDuration().toMillis()));
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        callback.run();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return properties.isEnabled();
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE - 100;
    }
}
