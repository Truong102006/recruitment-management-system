package vn.rms.adapters.cv;

import java.time.Duration;
import java.util.Optional;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

/** S3 versioned CV objects and short-lived presigned reads. */
public final class S3CvObjectStore implements CvObjectStore, AutoCloseable {
    private final S3Client client;
    private final S3Presigner presigner;
    private final String bucket;
    private final boolean autoCreateBucket;
    private volatile boolean bucketReady;

    public S3CvObjectStore(S3Client client, S3Presigner presigner, String bucket) {
        this(client, presigner, bucket, false);
    }

    public S3CvObjectStore(S3Client client, S3Presigner presigner, String bucket, boolean autoCreateBucket) {
        this.client = client;
        this.presigner = presigner;
        this.bucket = bucket;
        this.autoCreateBucket = autoCreateBucket;
    }

    @Override
    public String putNew(String objectKey, byte[] bytes) {
        if (bytes == null || bytes.length < 1 || bytes.length > 10_485_760) {
            throw new IllegalArgumentException("CV object size is outside the allowed range");
        }
        ensureBucket();
        var response = client.putObject(PutObjectRequest.builder().bucket(bucket).key(objectKey)
                .contentType("application/pdf").build(), RequestBody.fromBytes(bytes));
        return response.versionId() == null ? "null" : response.versionId();
    }

    @Override
    public byte[] readVersion(String objectKey, String versionId) {
        try (var stream = client.getObject(getRequest(objectKey, versionId))) {
            byte[] bytes = stream.readNBytes(10_485_761);
            if (bytes.length < 1 || bytes.length > 10_485_760) {
                throw new IllegalStateException("CV object size is outside the allowed range");
            }
            return bytes;
        } catch (java.io.IOException failure) {
            throw new IllegalStateException("Could not read CV object", failure);
        }
    }

    @Override
    public void deleteVersion(String objectKey, String versionId) {
        DeleteObjectRequest.Builder request = DeleteObjectRequest.builder().bucket(bucket).key(objectKey);
        if (!"null".equals(versionId)) request.versionId(versionId);
        client.deleteObject(request.build());
    }

    @Override
    public String signedDownload(String objectKey, String versionId, int seconds) {
        int ttl = Math.max(1, Math.min(300, seconds));
        return presigner.presignGetObject(GetObjectPresignRequest.builder().signatureDuration(Duration.ofSeconds(ttl))
                .getObjectRequest(getRequest(objectKey, versionId)).build()).url().toExternalForm();
    }

    @Override
    public Optional<SignedObject> verifySignedDownload(String token) {
        return Optional.empty();
    }

    private GetObjectRequest getRequest(String objectKey, String versionId) {
        GetObjectRequest.Builder request = GetObjectRequest.builder().bucket(bucket).key(objectKey);
        if (!"null".equals(versionId)) request.versionId(versionId);
        return request.build();
    }

    private synchronized void ensureBucket() {
        if (!autoCreateBucket || bucketReady) return;
        try {
            client.headBucket(builder -> builder.bucket(bucket));
        } catch (software.amazon.awssdk.services.s3.model.S3Exception missing) {
            if (missing.statusCode() != 404) throw missing;
            try {
                client.createBucket(builder -> builder.bucket(bucket));
            } catch (software.amazon.awssdk.services.s3.model.S3Exception conflict) {
                if (conflict.statusCode() != 409) throw conflict;
            }
        }
        bucketReady = true;
    }

    @Override
    public void close() {
        presigner.close();
        client.close();
    }
}
