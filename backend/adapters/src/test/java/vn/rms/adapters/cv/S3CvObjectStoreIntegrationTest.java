package vn.rms.adapters.cv;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.BucketVersioningStatus;
import software.amazon.awssdk.services.s3.model.VersioningConfiguration;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Testcontainers
@EnabledIfEnvironmentVariable(named = "RMS_MINIO_TESTS", matches = "true")
class S3CvObjectStoreIntegrationTest {
    @Container
    private static final GenericContainer<?> MINIO = new GenericContainer<>(
            System.getProperty("rms.minio.testImage", "quay.io/minio/minio:RELEASE.2025-04-22T22-12-26Z"))
            .withEnv("MINIO_ROOT_USER", "rms-test-user")
            .withEnv("MINIO_ROOT_PASSWORD", "rms-test-password")
            .withCommand("server", "/data")
            .withExposedPorts(9000)
            .waitingFor(Wait.forHttp("/minio/health/ready").forPort(9000));

    @Test
    void storesReadsSignsAndDeletesTheExactObjectVersion() throws Exception {
        URI endpoint = URI.create("http://" + MINIO.getHost() + ":" + MINIO.getMappedPort(9000));
        var credentials = StaticCredentialsProvider.create(AwsBasicCredentials.create("rms-test-user", "rms-test-password"));
        var config = S3Configuration.builder().pathStyleAccessEnabled(true).build();
        var client = S3Client.builder().endpointOverride(endpoint).region(Region.US_EAST_1)
                .credentialsProvider(credentials).serviceConfiguration(config).build();
        var presigner = S3Presigner.builder().endpointOverride(endpoint).region(Region.US_EAST_1)
                .credentialsProvider(credentials).serviceConfiguration(config).build();
        try (var store = new S3CvObjectStore(client, presigner, "test-cv")) {
            client.createBucket(builder -> builder.bucket("test-cv"));
            client.putBucketVersioning(builder -> builder.bucket("test-cv")
                    .versioningConfiguration(VersioningConfiguration.builder()
                            .status(BucketVersioningStatus.ENABLED).build()));
            byte[] original = "%PDF-1.4\nendobj\n%%EOF".getBytes(StandardCharsets.US_ASCII);
            String version = store.putNew("cv/test/object", original);
            assertThat(version).isNotEqualTo("null");
            assertThat(store.readVersion("cv/test/object", version)).isEqualTo(original);
            String url = store.signedDownload("cv/test/object", version, 300);
            var response = HttpClient.newHttpClient().send(HttpRequest.newBuilder(URI.create(url)).GET().build(),
                    HttpResponse.BodyHandlers.ofByteArray());
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).isEqualTo(original);
            store.deleteVersion("cv/test/object", version);
        }
    }
}
