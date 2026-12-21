package vn.rms.worker;

import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

public class RmsWorkerApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(WorkerConfiguration.class)
                .web(WebApplicationType.NONE)
                .run(args);
    }
}
