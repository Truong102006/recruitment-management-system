package com.rms.rules;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 Unit Test aligned 1-1 with Lab 2 Function3: validateCvFileUpload (UTCID01..UTCID10).
 * Author: Phan Viet Thien (MSSV: 24521666) — Module B.
 */
@DisplayName("Lab 3 — Function3: CvUploadRules.validateCvFileUpload (UTCID01..UTCID10)")
class CvUploadRulesTest {

    private static CvUploadRules.UploadRequest validBase() {
        return new CvUploadRules.UploadRequest(
                true,
                true,
                "NguyenVanA_CV.pdf",
                "application/pdf",
                200_000L,
                true,
                3,
                CvUploadRules.ScanOutcome.CLEAN
        );
    }

    @Test
    @DisplayName("UTCID01 (N): Valid PDF (~200 KB), %PDF-, 0..19 active CVs, clean & owned -> READY")
    void utcid01_validPdfUploadReady() {
        var result = CvUploadRules.validateCvFileUpload(validBase());
        assertEquals("READY", result.status());
        assertEquals("NguyenVanA_CV.pdf", result.normalizedFileName());
        assertEquals(200_000L, result.sizeBytes());
        assertEquals("CV validated & READY", result.message());
    }

    @Test
    @DisplayName("UTCID02 (B): Reject empty file (0 bytes)")
    void utcid02_rejectEmptyFileZeroBytes() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "empty.pdf", "application/pdf", 0L, true, 0, CvUploadRules.ScanOutcome.CLEAN);
        var ex = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(req));
        assertEquals("UNSUPPORTED_MEDIA_TYPE", ex.getCode());
        assertEquals(415, ex.getHttpStatus());
    }

    @Test
    @DisplayName("UTCID03 (B): Reject oversized file (10,485,761 bytes = 10 MiB + 1 B)")
    void utcid03_rejectOversizedFile() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "large.pdf", "application/pdf", 10_485_761L, true, 0, CvUploadRules.ScanOutcome.CLEAN);
        var ex = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(req));
        assertEquals("FILE_TOO_LARGE", ex.getCode());
        assertEquals(413, ex.getHttpStatus());
    }

    @Test
    @DisplayName("UTCID04 (A): Reject invalid extension (.docx) or MIME (text/plain)")
    void utcid04_rejectInvalidExtensionOrMime() {
        var docxReq = new CvUploadRules.UploadRequest(
                true, true, "resume.docx", "application/pdf", 200_000L, true, 1, CvUploadRules.ScanOutcome.CLEAN);
        var docxEx = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(docxReq));
        assertEquals("UNSUPPORTED_MEDIA_TYPE", docxEx.getCode());
        assertEquals(415, docxEx.getHttpStatus());

        var textMimeReq = new CvUploadRules.UploadRequest(
                true, true, "resume.pdf", "text/plain", 200_000L, true, 1, CvUploadRules.ScanOutcome.CLEAN);
        var textEx = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(textMimeReq));
        assertEquals("UNSUPPORTED_MEDIA_TYPE", textEx.getCode());
        assertEquals(415, textEx.getHttpStatus());
    }

    @Test
    @DisplayName("UTCID05 (A): Reject invalid magic bytes / corrupted / encrypted PDF")
    void utcid05_rejectInvalidMagicOrEncryptedPdf() {
        var badMagic = new CvUploadRules.UploadRequest(
                true, true, "fake.pdf", "application/pdf", 200_000L, false, 1, CvUploadRules.ScanOutcome.CLEAN);
        var badMagicEx = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(badMagic));
        assertEquals("UNSUPPORTED_MEDIA_TYPE", badMagicEx.getCode());
        assertEquals(415, badMagicEx.getHttpStatus());

        var encrypted = new CvUploadRules.UploadRequest(
                true, true, "locked.pdf", "application/pdf", 200_000L, true, 1, CvUploadRules.ScanOutcome.ENCRYPTED);
        var encEx = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(encrypted));
        assertEquals("REJECTED_ENCRYPTED", encEx.getCode());
        assertEquals(422, encEx.getHttpStatus());
        assertFalse(encEx.isKeepQuarantined());
    }

    @Test
    @DisplayName("UTCID06 (B): Reject when candidate already has 20 active CVs (quota reached)")
    void utcid06_rejectQuotaReachedTwenty() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "cv21.pdf", "application/pdf", 200_000L, true, 20, CvUploadRules.ScanOutcome.CLEAN);
        var ex = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(req));
        assertEquals("STATE_CONFLICT", ex.getCode());
        assertEquals(409, ex.getHttpStatus());
    }

    @Test
    @DisplayName("UTCID07 (A): Scanner technical failure throws and keeps file quarantined (never READY/MALWARE)")
    void utcid07_scannerTechnicalFailureKeepsQuarantined() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "resume.pdf", "application/pdf", 200_000L, true, 2, CvUploadRules.ScanOutcome.TECHNICAL_FAILURE);
        var ex = assertThrows(CvUploadRules.UploadValidationException.class,
                () -> CvUploadRules.validateCvFileUpload(req));
        assertEquals("SCANNER_TECHNICAL_FAILURE", ex.getCode());
        assertTrue(ex.isKeepQuarantined());
        assertNotEquals("REJECTED_MALWARE", ex.getCode());
    }

    @Test
    @DisplayName("UTCID08 (B): Allow 19 active CVs (upper valid quota boundary) -> READY")
    void utcid08_allowNineteenActiveCvsBoundary() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "cv20.pdf", "application/pdf", 200_000L, true, 19, CvUploadRules.ScanOutcome.CLEAN);
        var result = CvUploadRules.validateCvFileUpload(req);
        assertEquals("READY", result.status());
    }

    @Test
    @DisplayName("UTCID09 (B): Allow minimum valid size boundary (1 byte) when signature verified -> READY")
    void utcid09_allowMinimumSizeOneByte() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "min.pdf", "application/pdf", 1L, true, 0, CvUploadRules.ScanOutcome.CLEAN);
        var result = CvUploadRules.validateCvFileUpload(req);
        assertEquals("READY", result.status());
        assertEquals(1L, result.sizeBytes());
    }

    @Test
    @DisplayName("UTCID10 (B): Allow maximum valid size boundary (10,485,760 bytes = 10 MiB) -> READY")
    void utcid10_allowMaximumSizeTenMiB() {
        var req = new CvUploadRules.UploadRequest(
                true, true, "max.pdf", "application/pdf", 10_485_760L, true, 0, CvUploadRules.ScanOutcome.CLEAN);
        var result = CvUploadRules.validateCvFileUpload(req);
        assertEquals("READY", result.status());
        assertEquals(10_485_760L, result.sizeBytes());
    }
}
