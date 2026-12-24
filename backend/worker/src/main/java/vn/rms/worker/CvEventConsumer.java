package vn.rms.worker;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import vn.rms.adapters.cv.CvObjectStore;
import vn.rms.adapters.cv.PdfSafetyInspector;

@Component
public class CvEventConsumer {
    private static final Logger LOGGER = LoggerFactory.getLogger(CvEventConsumer.class);

    private final JdbcCvWorkerRepository repository;
    private final CvObjectStore objectStore;
    private final PdfSafetyInspector inspector;

    public CvEventConsumer(JdbcCvWorkerRepository repository, CvObjectStore objectStore,
            PdfSafetyInspector inspector) {
        this.repository = repository;
        this.objectStore = objectStore;
        this.inspector = inspector;
    }

    public void consume(OutboxEventRecord event) {
        UUID cvId = requiredCvId(event.payload());
        switch (event.eventType()) {
            case "cv.scan_requested" -> scan(cvId);
            case "cv.delete_requested" -> delete(cvId);
            default -> throw new IllegalArgumentException("Unsupported CV event type");
        }
    }

    public void scan(UUID cvId) {
        CvScanRecord scan = repository.claimScan(cvId, UUID.randomUUID());
        if (scan == null) return;

        String outcome = "TECHNICAL_FAILURE";
        String reason = "TECHNICAL_FAILURE";
        try {
            byte[] bytes = objectStore.readVersion(scan.objectKey(), scan.storageVersionId());
            if (!checksum(bytes).equals(scan.checksumSha256())) {
                outcome = "REJECTED";
                reason = "CHECKSUM_MISMATCH";
            } else {
                PdfSafetyInspector.Verdict verdict = inspector.inspect(bytes);
                if (verdict == PdfSafetyInspector.Verdict.CLEAN) {
                    outcome = "READY";
                    reason = null;
                } else {
                    outcome = "REJECTED";
                    reason = verdict.name();
                }
            }
        } catch (RuntimeException failure) {
            LOGGER.warn("CV scan technical failure for {} ({})", cvId, safeFailureName(failure));
        }
        repository.finishScan(scan, outcome, reason);
    }

    private void delete(UUID cvId) {
        JdbcCvWorkerRepository.CvDeleteRecord deletion = repository.findPendingDelete(cvId);
        if (deletion == null) return;
        if (deletion.storageVersionId() != null) {
            objectStore.deleteVersion(deletion.objectKey(), deletion.storageVersionId());
        }
        repository.finishDelete(deletion);
    }

    static UUID requiredCvId(JsonNode payload) {
        String cvId = payload.path("cvId").asText(null);
        if (cvId == null || cvId.isBlank()) {
            throw new IllegalArgumentException("Missing outbox field cvId");
        }
        try {
            return UUID.fromString(cvId);
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("Invalid outbox field cvId", invalid);
        }
    }

    private static String checksum(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    private static String safeFailureName(RuntimeException failure) {
        String name = failure.getClass().getSimpleName();
        return name.isBlank() ? "RuntimeException" : name;
    }
}
