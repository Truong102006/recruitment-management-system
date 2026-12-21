package vn.rms.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"vn.rms.api", "vn.rms.adapters"})
public class RmsApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(RmsApiApplication.class, args);
    }
}
