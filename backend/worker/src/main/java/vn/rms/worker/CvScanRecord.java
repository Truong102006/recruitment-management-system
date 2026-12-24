package vn.rms.worker;

import java.util.UUID;

record CvScanRecord(
        UUID cvId,
        String objectKey,
        String storageVersionId,
        String checksumSha256,
        UUID leaseToken) {
}
