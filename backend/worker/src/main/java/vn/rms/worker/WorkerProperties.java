package vn.rms.worker;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "rms.worker")
public class WorkerProperties {
    private boolean enabled = true;
    private Duration pollInterval = Duration.ofSeconds(5);
    private int outboxBatchSize = 20;
    private int emailBatchSize = 20;
    private Duration leaseDuration = Duration.ofSeconds(120);
    private Duration heartbeatInterval = Duration.ofSeconds(30);

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Duration getPollInterval() { return pollInterval; }
    public void setPollInterval(Duration pollInterval) { this.pollInterval = pollInterval; }
    public int getOutboxBatchSize() { return outboxBatchSize; }
    public void setOutboxBatchSize(int outboxBatchSize) { this.outboxBatchSize = outboxBatchSize; }
    public int getEmailBatchSize() { return emailBatchSize; }
    public void setEmailBatchSize(int emailBatchSize) { this.emailBatchSize = emailBatchSize; }
    public Duration getLeaseDuration() { return leaseDuration; }
    public void setLeaseDuration(Duration leaseDuration) { this.leaseDuration = leaseDuration; }
    public Duration getHeartbeatInterval() { return heartbeatInterval; }
    public void setHeartbeatInterval(Duration heartbeatInterval) { this.heartbeatInterval = heartbeatInterval; }
}
