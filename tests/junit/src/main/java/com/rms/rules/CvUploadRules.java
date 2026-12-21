package com.rms.rules;

import java.text.Normalizer;

/**
 * Pure Java domain validation rules mirroring
 * apps/api/src/modules/cv/cv-warehouse.service.ts and
 * libs/platform/scanner/pdf-safety.inspector.ts
 * for Lab 2 Function3 (validateCvFileUpload) & Lab 3 JUnit 5 Automation (UC06 / BR06 / BR18).
 */
public final class CvUploadRules {

    public static final long MAX_CV_BYTES = 10_485_760L; // 10 MiB (BR06)
    public static final int MAX_ACTIVE_CVS = 20;         // Max non-DELETED CVs (BR06)
    public static final int MAX_FILENAME_CODE_POINTS = 255;

    public enum ScanOutcome {
        CLEAN, MALFORMED, ENCRYPTED, MALWARE, TECHNICAL_FAILURE
    }

    public record UploadRequest(
            boolean authenticatedAndVerified,
            boolean ownedByCandidate,
            String originalName,
            String mimeType,
            long sizeBytes,
            boolean hasValidPdfSignature,
            int activeCvCount,
            ScanOutcome scanOutcome
    ) {}

    public record UploadValidationResult(
            String status,
            String normalizedFileName,
            long sizeBytes,
            String message
    ) {}

    public static final class UploadValidationException extends RuntimeException {
        private final String code;
        private final int httpStatus;
        private final boolean keepQuarantined;

        public UploadValidationException(String code, int httpStatus, String message, boolean keepQuarantined) {
            super(message);
            this.code = code;
            this.httpStatus = httpStatus;
            this.keepQuarantined = keepQuarantined;
        }

        public String getCode() {
            return code;
        }

        public int getHttpStatus() {
            return httpStatus;
        }

        public boolean isKeepQuarantined() {
            return keepQuarantined;
        }
    }

    private CvUploadRules() {}

    public static String normalizePdfFilename(String rawName) {
        if (rawName == null) {
            throw new UploadValidationException(
                    "UNSUPPORTED_MEDIA_TYPE", 415, "A PDF filename is required", false);
        }
        StringBuilder cleaned = new StringBuilder(rawName.length());
        for (int i = 0; i < rawName.length(); ) {
            int cp = rawName.codePointAt(i);
            i += Character.charCount(cp);
            if (cp != '/' && cp != '\\' && cp > 31 && cp != 127) {
                cleaned.appendCodePoint(cp);
            }
        }
        String normalized = Normalizer.normalize(cleaned.toString().trim(), Normalizer.Form.NFC);
        int codePoints = normalized.codePointCount(0, normalized.length());
        if (normalized.isEmpty()
                || codePoints > MAX_FILENAME_CODE_POINTS
                || !normalized.toLowerCase().endsWith(".pdf")) {
            throw new UploadValidationException(
                    "UNSUPPORTED_MEDIA_TYPE", 415, "A PDF filename is required", false);
        }
        return normalized;
    }

    public static UploadValidationResult validateCvFileUpload(UploadRequest req) {
        if (req == null) {
            throw new UploadValidationException("VALIDATION_FAILED", 400, "Upload request is required", false);
        }
        if (!req.authenticatedAndVerified()) {
            throw new UploadValidationException(
                    "UNAUTHORIZED", 401, "Verified candidate session is required", false);
        }
        if (!req.ownedByCandidate()) {
            throw new UploadValidationException("RESOURCE_NOT_FOUND", 404, "CV not found", false);
        }
        String normalizedName = normalizePdfFilename(req.originalName());
        String baseMime = req.mimeType() == null
                ? ""
                : req.mimeType().split(";", 2)[0].trim().toLowerCase();
        if (!"application/pdf".equals(baseMime)) {
            throw new UploadValidationException(
                    "UNSUPPORTED_MEDIA_TYPE", 415, "PDF MIME type required", false);
        }
        if (req.activeCvCount() < 0) {
            throw new UploadValidationException(
                    "VALIDATION_FAILED", 400, "Active CV count must be >= 0", false);
        }
        if (req.activeCvCount() >= MAX_ACTIVE_CVS) {
            throw new UploadValidationException("STATE_CONFLICT", 409, "CV quota reached (max 20)", false);
        }
        if (req.sizeBytes() <= 0) {
            throw new UploadValidationException("UNSUPPORTED_MEDIA_TYPE", 415, "Empty CV file", false);
        }
        if (req.sizeBytes() > MAX_CV_BYTES) {
            throw new UploadValidationException("FILE_TOO_LARGE", 413, "CV exceeds 10 MiB", false);
        }
        if (!req.hasValidPdfSignature()) {
            throw new UploadValidationException(
                    "UNSUPPORTED_MEDIA_TYPE", 415, "PDF signature (%PDF-) required", false);
        }
        ScanOutcome outcome = req.scanOutcome() == null ? ScanOutcome.TECHNICAL_FAILURE : req.scanOutcome();
        return switch (outcome) {
            case CLEAN -> new UploadValidationResult(
                    "READY", normalizedName, req.sizeBytes(), "CV validated & READY");
            case TECHNICAL_FAILURE -> throw new UploadValidationException(
                    "SCANNER_TECHNICAL_FAILURE",
                    503,
                    "Scanner technical failure; file remains quarantined",
                    true);
            case MALFORMED, ENCRYPTED, MALWARE -> throw new UploadValidationException(
                    "REJECTED_" + outcome.name(),
                    422,
                    "CV rejected by safety inspector: " + outcome.name(),
                    false);
        };
    }
}
