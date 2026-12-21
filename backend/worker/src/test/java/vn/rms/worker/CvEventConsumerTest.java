package vn.rms.worker;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import vn.rms.adapters.cv.CvObjectStore;
import vn.rms.adapters.cv.PdfSafetyInspector;

class CvEventConsumerTest {
    @Test
    void onlyCleanFileWithMatchingChecksumBecomesReady() throws Exception {
        JdbcCvWorkerRepository repository = mock(JdbcCvWorkerRepository.class);
        CvObjectStore store = mock(CvObjectStore.class);
        PdfSafetyInspector inspector = new PdfSafetyInspector();
        byte[] pdf = "%PDF-1.4\n1 0 obj\nendobj\n%%EOF".getBytes(StandardCharsets.US_ASCII);
        UUID id = UUID.randomUUID();
        String checksum = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(pdf));
        CvScanRecord scan = new CvScanRecord(id, "cv/test", "v1", checksum, UUID.randomUUID());
        when(repository.claimScan(eq(id), any(UUID.class))).thenReturn(scan);
        when(store.readVersion("cv/test", "v1")).thenReturn(pdf);
        new CvEventConsumer(repository, store, inspector).scan(id);
        verify(repository).finishScan(scan, "READY", null);
    }

    @Test
    void checksumMismatchRejectsAndStorageFailureRemainsRetryable() {
        JdbcCvWorkerRepository repository = mock(JdbcCvWorkerRepository.class);
        CvObjectStore store = mock(CvObjectStore.class);
        UUID id = UUID.randomUUID();
        CvScanRecord scan = new CvScanRecord(id, "cv/test", "v1", "wrong", UUID.randomUUID());
        when(repository.claimScan(eq(id), any(UUID.class))).thenReturn(scan);
        when(store.readVersion("cv/test", "v1")).thenReturn(new byte[] {1})
                .thenThrow(new IllegalStateException("unavailable"));
        CvEventConsumer consumer = new CvEventConsumer(repository, store, new PdfSafetyInspector());
        consumer.scan(id);
        consumer.scan(id);
        verify(repository).finishScan(scan, "REJECTED", "CHECKSUM_MISMATCH");
        verify(repository).finishScan(scan, "TECHNICAL_FAILURE", "TECHNICAL_FAILURE");
    }
}
