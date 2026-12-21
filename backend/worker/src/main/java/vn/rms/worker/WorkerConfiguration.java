package vn.rms.worker;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication(scanBasePackages = {"vn.rms.worker", "vn.rms.adapters"})
@EnableConfigurationProperties(WorkerProperties.class)
public class WorkerConfiguration {
}
