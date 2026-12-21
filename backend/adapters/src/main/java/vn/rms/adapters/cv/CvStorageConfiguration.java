package vn.rms.adapters.cv;

import java.nio.file.Path;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

/** Shared storage and scanner bindings used by both the API and worker applications. */
@Configuration
public class CvStorageConfiguration {
    @Bean
    CvObjectStore cvObjectStore(
            @Value("${CV_LOCAL_STORAGE_DIR:${java.io.tmpdir}/rms-cv-storage}") String root,
            @Value("${SESSION_SECRET:default_session_secret_for_development_min_32_chars}") String signingSecret,
            @Value("${CV_PUBLIC_BASE_URL:}") String publicBaseUrl,
            @Value("${CV_STORAGE_DRIVER:}") String storageDriver,
            @Value("${S3_ENDPOINT:}") String endpoint,
            @Value("${S3_BUCKET:}") String bucket,
            @Value("${S3_REGION:us-east-1}") String region,
            @Value("${S3_ACCESS_KEY_ID:}") String accessKey,
            @Value("${S3_SECRET_ACCESS_KEY:}") String secretKey,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment) {
        boolean useS3 = !"local".equalsIgnoreCase(storageDriver)
                && !endpoint.isBlank() && !bucket.isBlank();
        if (!useS3) {
            if ("s3".equalsIgnoreCase(storageDriver)) {
                throw new IllegalStateException("S3_ENDPOINT and S3_BUCKET are required for CV storage");
            }
            return new LocalCvObjectStore(Path.of(root), signingSecret, publicBaseUrl);
        }
        var credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey));
        var configuration = S3Configuration.builder().pathStyleAccessEnabled(true).build();
        var client = S3Client.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
                .credentialsProvider(credentials).serviceConfiguration(configuration).build();
        var presigner = S3Presigner.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
                .credentialsProvider(credentials).serviceConfiguration(configuration).build();
        return new S3CvObjectStore(client, presigner, bucket, !"production".equalsIgnoreCase(environment));
    }

    @Bean
    PdfSafetyInspector pdfSafetyInspector(
            @Value("${SCANNER_ENABLED:false}") boolean enabled,
            @Value("${SCANNER_HOST:127.0.0.1}") String host,
            @Value("${SCANNER_PORT:3310}") int port,
            @Value("${SCANNER_TIMEOUT_MILLIS:5000}") int timeoutMillis) {
        return enabled ? new PdfSafetyInspector(host, port, timeoutMillis) : new PdfSafetyInspector();
    }
}
