package vn.rms.adapters.cv;

import java.util.Optional;

/** Immutable, versioned storage contract shared by the API and background worker. */
public interface CvObjectStore {
    record SignedObject(String objectKey, String versionId) {}

    String putNew(String objectKey, byte[] bytes);

    byte[] readVersion(String objectKey, String versionId);

    void deleteVersion(String objectKey, String versionId);

    String signedDownload(String objectKey, String versionId, int seconds);

    Optional<SignedObject> verifySignedDownload(String token);
}
