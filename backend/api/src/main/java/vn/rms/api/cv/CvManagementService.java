package vn.rms.api.cv;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.ObjectMapper;
import vn.rms.adapters.cv.CvObjectStore;
import vn.rms.adapters.cv.PdfSafetyInspector;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@Service
public class CvManagementService {
    public static final int MAX_CV_BYTES = 10_485_760;
    private static final String CV_COLUMNS = "id, candidate_id, version_no, original_name, object_key, "
            + "size_bytes, checksum_sha256, status, scan_reason, upload_expires_at, storage_version_id, version";
    private final JdbcTemplate jdbc;
    private final TransactionTemplate transactions;
    private final ObjectMapper json;
    private final CvObjectStore store;
    private final PdfSafetyInspector inspector;

    public CvManagementService(JdbcTemplate jdbc, TransactionTemplate transactions, ObjectMapper json,
            CvObjectStore store, PdfSafetyInspector inspector) {
        this.jdbc = jdbc;
        this.transactions = transactions;
        this.json = json;
        this.store = store;
        this.inspector = inspector;
    }

    public record UploadReservation(UUID cvId, UUID attemptId, int versionNo, String status) {}
    public record ScanResult(String outcome, String status, String scanReason) {}

    public String normalizePdfFilename(String value) {
        if (value == null) throw unsupported("A PDF filename is required");
        StringBuilder filtered = new StringBuilder();
        value.codePoints().filter(codePoint -> codePoint != '/' && codePoint != '\\'
                && codePoint > 31 && codePoint != 127).forEach(filtered::appendCodePoint);
        String name = Normalizer.normalize(filtered.toString().trim(), Normalizer.Form.NFC);
        if (name.isBlank() || name.codePointCount(0, name.length()) > 255 || !name.matches("(?i).*\\.pdf$")) {
            throw unsupported("A PDF filename is required");
        }
        return name;
    }

    public UploadReservation initiate(SessionAuthContext session, String originalName) {
        String name = normalizePdfFilename(originalName);
        return transactions.execute(status -> {
            UUID candidateId = requireCandidate(session, true);
            Integer active = jdbc.queryForObject(
                    "SELECT count(*) FROM cv_version WHERE candidate_id = ? AND status <> 'DELETED'",
                    Integer.class, candidateId);
            if (active != null && active >= 20) throw conflict("STATE_CONFLICT", "CV quota reached");
            Integer nextNo = jdbc.queryForObject(
                    "SELECT coalesce(max(version_no), 0) + 1 FROM cv_version WHERE candidate_id = ?",
                    Integer.class, candidateId);
            UUID cvId = UUID.randomUUID();
            UUID attemptId = UUID.randomUUID();
            int versionNo = nextNo == null ? 1 : nextNo;
            String objectKey = "cv/" + candidateId + "/" + cvId + "/" + attemptId;
            jdbc.update("""
                    INSERT INTO cv_version (id, candidate_id, version_no, original_name, object_key,
                        status, upload_attempt_id, upload_expires_at)
                    VALUES (?, ?, ?, ?, ?, 'PENDING_UPLOAD', ?, clock_timestamp() + interval '24 hours')
                    """, cvId, candidateId, versionNo, name, objectKey, attemptId);
            return new UploadReservation(cvId, attemptId, versionNo, "PENDING_UPLOAD");
        });
    }

    public Map<String, Object> upload(SessionAuthContext session, UUID cvId, UUID attemptId,
            String contentType, InputStream input) {
        if (!"application/pdf".equals(normalizeMimeType(contentType))) {
            throw unsupported("PDF MIME type required");
        }
        CvUploadRow cv = transactions.execute(status -> {
            UUID candidateId = requireCandidate(session, false);
            CvUploadRow row = owned(candidateId, cvId, true);
            if (!"PENDING_UPLOAD".equals(row.status()) || !attemptId.equals(row.uploadAttemptId())
                    || !row.uploadExpiresAt().isAfter(Instant.now())) {
                throw conflict("STATE_CONFLICT", "Upload attempt is no longer active");
            }
            return row;
        });
        if (cv == null) throw new IllegalStateException("Upload reservation disappeared");
        byte[] bytes = readBounded(input);
        if (!hasPdfSignature(bytes)) throw unsupported("PDF signature required");
        String checksum = sha256(bytes);
        String storageVersionId = store.putNew(cv.objectKey(), bytes);
        transactions.executeWithoutResult(status -> {
            UUID candidateId = requireCandidate(session, false);
            if (!candidateId.equals(cv.candidateId())) throw forbidden("Candidate identity changed");
            int updated = jdbc.update("""
                    UPDATE cv_version SET status = 'QUARANTINED', storage_version_id = ?, size_bytes = ?,
                        mime_type = 'application/pdf', checksum_sha256 = ?, version = version + 1
                    WHERE id = ? AND candidate_id = ? AND upload_attempt_id = ? AND status = 'PENDING_UPLOAD'
                      AND upload_expires_at > clock_timestamp()
                    """, storageVersionId, bytes.length, checksum, cvId, candidateId, attemptId);
            if (updated != 1) throw conflict("STATE_CONFLICT", "Upload attempt already finalized");
            appendEvent(cvId, "cv.scan_requested", Map.of("cvId", cvId));
        });
        return Map.of("cvId", cvId, "status", "QUARANTINED");
    }

    public ScanResult complete(SessionAuthContext session, UUID cvId) {
        CvUploadRow cv = transactions.execute(status -> {
            UUID candidateId = requireCandidate(session, false);
            return owned(candidateId, cvId, true);
        });
        if (cv == null) throw notFound("CV not found");
        String lease = UUID.randomUUID().toString();
        CvUploadRow claimed = transactions.execute(status -> {
            List<CvUploadRow> rows = jdbc.query("""
                    UPDATE cv_version SET status = 'SCANNING', lease_token = ?::uuid,
                        scan_locked_until = clock_timestamp() + interval '5 minutes',
                        scan_attempt_count = scan_attempt_count + 1, version = version + 1
                    WHERE id = ? AND candidate_id = ? AND storage_version_id IS NOT NULL
                      AND (status = 'QUARANTINED' OR
                           (status = 'SCANNING' AND scan_locked_until < clock_timestamp()))
                      AND (scan_next_retry_at IS NULL OR scan_next_retry_at <= clock_timestamp())
                    RETURNING
                    """ + CV_COLUMNS + ", upload_attempt_id", this::mapUploadRow, lease, cvId, cv.candidateId());
            return rows.isEmpty() ? null : rows.getFirst();
        });
        if (claimed == null) return currentScanResult(cvId, cv.candidateId());
        String outcome = "TECHNICAL_FAILURE";
        String reason = "TECHNICAL_FAILURE";
        try {
            byte[] bytes = store.readVersion(claimed.objectKey(), claimed.storageVersionId());
            if (!sha256(bytes).equals(claimed.checksumSha256())) {
                outcome = "REJECTED";
                reason = "CHECKSUM_MISMATCH";
            } else {
                PdfSafetyInspector.Verdict verdict = inspector.inspect(bytes);
                outcome = verdict == PdfSafetyInspector.Verdict.CLEAN ? "READY" : "REJECTED";
                reason = verdict == PdfSafetyInspector.Verdict.CLEAN ? null : verdict.name();
            }
        } catch (RuntimeException failure) {
            // Keep the file quarantined and retryable without writing file bytes, URLs, or PII to logs.
            java.util.logging.Logger.getLogger(CvManagementService.class.getName()).warning(
                    "CV inspection failed for id=" + cvId + " type=" + failure.getClass().getSimpleName());
        }
        String finalOutcome = outcome;
        String finalReason = reason;
        boolean finished = transactions.execute(status -> jdbc.update("""
                UPDATE cv_version SET status = CASE WHEN ? = 'TECHNICAL_FAILURE' THEN 'QUARANTINED' ELSE ? END,
                    scan_reason = ?, lease_token = NULL, scan_locked_until = NULL,
                    scan_next_retry_at = CASE WHEN ? = 'TECHNICAL_FAILURE'
                        THEN clock_timestamp() + interval '5 minutes' ELSE NULL END,
                    ready_at = CASE WHEN ? = 'READY' THEN clock_timestamp() ELSE NULL END,
                    version = version + 1
                WHERE id = ? AND lease_token = ?::uuid AND status = 'SCANNING'
                  AND scan_locked_until > clock_timestamp()
                """, finalOutcome, finalOutcome, finalReason, finalOutcome, finalOutcome, cvId, lease) == 1);
        if (!finished) return currentScanResult(cvId, cv.candidateId());
        return new ScanResult(outcome, "READY".equals(outcome) ? "READY"
                : "REJECTED".equals(outcome) ? "REJECTED" : "QUARANTINED", reason);
    }

    public List<Map<String, Object>> list(SessionAuthContext session) {
        UUID candidateId = requireCandidate(session, false);
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT c.id, c.version_no AS "versionNo", c.original_name AS "originalName",
                       c.size_bytes AS "sizeBytes", c.status, c.scan_reason AS "scanReason",
                       c.created_at AS "createdAt",
                       (SELECT count(*) FROM application a WHERE a.candidate_id = c.candidate_id
                         AND (a.original_cv_version_id = c.id OR a.current_cv_version_id = c.id)) AS "applicationCount",
                       (EXISTS (SELECT 1 FROM application a WHERE a.candidate_id = c.candidate_id
                         AND (a.original_cv_version_id = c.id OR a.current_cv_version_id = c.id))
                        OR EXISTS (SELECT 1 FROM application_history h WHERE h.candidate_id = c.candidate_id
                         AND (h.old_cv_id = c.id OR h.new_cv_id = c.id))
                        OR EXISTS (SELECT 1 FROM cv_change_request r WHERE r.candidate_id = c.candidate_id
                         AND (r.new_cv_id = c.id OR r.base_cv_version_id = c.id)) ) AS referenced
                FROM cv_version c WHERE c.candidate_id = ? AND c.status <> 'DELETED'
                ORDER BY c.version_no DESC, c.id DESC
                """, candidateId);
        UUID defaultReady = rows.stream().filter(row -> "READY".equals(row.get("status")))
                .map(row -> (UUID) row.get("id")).findFirst().orElse(null);
        List<Map<String, Object>> result = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows) {
            UUID id = (UUID) row.get("id");
            String status = (String) row.get("status");
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", id);
            item.put("fileName", row.get("originalName"));
            item.put("fileSize", row.get("sizeBytes") == null ? 0 : ((Number) row.get("sizeBytes")).longValue());
            item.put("fileUrl", "READY".equals(status) ? "/api/cv/" + id + "/download" : "");
            item.put("status", status);
            item.put("isDefault", id.equals(defaultReady));
            Object createdAt = row.get("createdAt");
            item.put("uploadedAt", createdAt instanceof java.sql.Timestamp timestamp
                    ? timestamp.toInstant().toString() : createdAt.toString());
            item.put("applicationCount", ((Number) row.get("applicationCount")).intValue());
            item.put("referenced", Boolean.TRUE.equals(row.get("referenced")));
            item.put("versionNo", row.get("versionNo"));
            item.put("scanReason", row.get("scanReason"));
            result.add(item);
        }
        return result;
    }

    public String download(SessionAuthContext session, UUID cvId) {
        UUID candidateId = requireCandidate(session, false);
        CvUploadRow cv = owned(candidateId, cvId, false);
        if (!"READY".equals(cv.status()) || cv.storageVersionId() == null) {
            throw conflict("STATE_CONFLICT", "CV is not ready");
        }
        return store.signedDownload(cv.objectKey(), cv.storageVersionId(), 300);
    }

    public String downloadForRecruiter(SessionAuthContext session, UUID cvId, UUID companyId) {
        if (session == null || session.session() == null) throw unauthorized("Session cookie required");
        UUID recruiterId = session.session().userId();
        Boolean allowed = jdbc.queryForObject("""
                SELECT EXISTS (
                  SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                  JOIN company_membership m ON m.user_id = u.id
                  WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                    AND r.role = 'RECRUITER' AND m.company_id = ? AND m.active = TRUE
                    AND m.role IN ('OWNER', 'RECRUITER'))
                """, Boolean.class, recruiterId, companyId);
        if (!Boolean.TRUE.equals(allowed)) throw notFound("CV not found");
        Boolean linked = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM application a JOIN job_post j ON j.id = a.job_id
                  WHERE j.company_id = ? AND (a.original_cv_version_id = ? OR a.current_cv_version_id = ?))
                  OR EXISTS (SELECT 1 FROM cv_change_request r JOIN application a ON a.id = r.application_id
                    JOIN job_post j ON j.id = a.job_id WHERE j.company_id = ?
                    AND (r.new_cv_id = ? OR r.base_cv_version_id = ?))
                """, Boolean.class, companyId, cvId, cvId, companyId, cvId, cvId);
        if (!Boolean.TRUE.equals(linked)) throw notFound("CV not found");
        CvUploadRow cv = find(cvId);
        if (cv == null || !"READY".equals(cv.status()) || cv.storageVersionId() == null) {
            throw conflict("STATE_CONFLICT", "CV file is not available");
        }
        return store.signedDownload(cv.objectKey(), cv.storageVersionId(), 300);
    }

    public void requestDelete(SessionAuthContext session, UUID cvId) {
        transactions.executeWithoutResult(status -> {
            UUID candidateId = requireCandidate(session, true);
            CvUploadRow cv = owned(candidateId, cvId, true);
            if (!List.of("READY", "REJECTED", "QUARANTINED").contains(cv.status())) {
                throw conflict("STATE_CONFLICT", "CV cannot be deleted in this state");
            }
            Boolean referenced = jdbc.queryForObject("""
                    SELECT EXISTS (SELECT 1 FROM application WHERE candidate_id = ?
                        AND (original_cv_version_id = ? OR current_cv_version_id = ?))
                      OR EXISTS (SELECT 1 FROM application_history WHERE candidate_id = ?
                        AND (old_cv_id = ? OR new_cv_id = ?))
                      OR EXISTS (SELECT 1 FROM cv_change_request WHERE candidate_id = ?
                        AND (new_cv_id = ? OR base_cv_version_id = ?))
                    """, Boolean.class, candidateId, cvId, cvId, candidateId, cvId, cvId, candidateId, cvId, cvId);
            if (Boolean.TRUE.equals(referenced)) throw conflict("STATE_CONFLICT", "CV is referenced");
            jdbc.update("UPDATE cv_version SET status = 'DELETE_PENDING', delete_requested_at = clock_timestamp(), "
                    + "version = version + 1 WHERE id = ?", cvId);
            appendEvent(cvId, "cv.delete_requested", Map.of("cvId", cvId));
        });
        try {
            deleteObject(cvId);
        } catch (RuntimeException failure) {
            java.util.logging.Logger.getLogger(CvManagementService.class.getName()).warning(
                    "Deferred CV deletion for id=" + cvId + " type=" + failure.getClass().getSimpleName());
        }
    }

    public byte[] readSigned(String token) {
        Optional<CvObjectStore.SignedObject> verified = store.verifySignedDownload(token);
        if (verified.isEmpty()) throw notFound("Signed download link is invalid or expired");
        CvObjectStore.SignedObject object = verified.get();
        try {
            return store.readVersion(object.objectKey(), object.versionId());
        } catch (RuntimeException missing) {
            throw notFound("Signed download file not found");
        }
    }

    public void deleteObject(UUID cvId) {
        CvUploadRow cv = find(cvId);
        if (cv == null || !"DELETE_PENDING".equals(cv.status())) return;
        if (cv.storageVersionId() != null) store.deleteVersion(cv.objectKey(), cv.storageVersionId());
        transactions.executeWithoutResult(status -> jdbc.update("""
                UPDATE cv_version SET status = 'DELETED', deleted_at = clock_timestamp(), version = version + 1
                WHERE id = ? AND status = 'DELETE_PENDING' AND storage_version_id IS NOT DISTINCT FROM ?
                """, cvId, cv.storageVersionId()));
    }

    private ScanResult currentScanResult(UUID cvId, UUID candidateId) {
        CvUploadRow current = owned(candidateId, cvId, false);
        String outcome = "READY".equals(current.status()) ? "READY"
                : "REJECTED".equals(current.status()) ? "REJECTED" : "SKIPPED";
        return new ScanResult(outcome, current.status(), current.scanReason());
    }

    private UUID requireCandidate(SessionAuthContext session, boolean lock) {
        if (session == null || session.session() == null) throw unauthorized("Session cookie required");
        UUID candidateId = session.session().userId();
        String sql = """
                SELECT u.status, u.email_verified_at,
                    EXISTS (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'CANDIDATE') AS candidate,
                    EXISTS (SELECT 1 FROM candidate_profile cp WHERE cp.user_id = u.id) AS profile
                FROM user_account u WHERE u.id = ?
                """ + (lock ? " FOR UPDATE OF u" : "");
        Map<String, Object> user;
        try {
            user = jdbc.queryForMap(sql, candidateId);
        } catch (EmptyResultDataAccessException missing) {
            throw notFound("User not found");
        }
        if (!"ACTIVE".equals(user.get("status"))) throw forbidden("User account is locked");
        if (user.get("email_verified_at") == null) {
            throw new IdentityAuthException(403, "EMAIL_NOT_VERIFIED", "Email verification required");
        }
        if (!Boolean.TRUE.equals(user.get("candidate"))) throw forbidden("User is not a candidate");
        if (!Boolean.TRUE.equals(user.get("profile"))) throw conflict("STATE_CONFLICT", "Candidate profile is missing");
        return candidateId;
    }

    private CvUploadRow owned(UUID candidateId, UUID cvId, boolean lock) {
        String sql = "SELECT " + CV_COLUMNS + ", upload_attempt_id FROM cv_version WHERE candidate_id = ? AND id = ?"
                + (lock ? " FOR UPDATE" : "");
        List<CvUploadRow> rows = jdbc.query(sql, this::mapUploadRow, candidateId, cvId);
        if (rows.isEmpty()) throw notFound("CV not found");
        return rows.getFirst();
    }

    private CvUploadRow find(UUID cvId) {
        List<CvUploadRow> rows = jdbc.query("SELECT " + CV_COLUMNS + ", upload_attempt_id FROM cv_version WHERE id = ?",
                this::mapUploadRow, cvId);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    private CvUploadRow mapUploadRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new CvUploadRow(rs.getObject("id", UUID.class), rs.getObject("candidate_id", UUID.class),
                rs.getInt("version_no"), rs.getString("original_name"), rs.getString("object_key"),
                (Long) rs.getObject("size_bytes"), rs.getString("checksum_sha256"), rs.getString("status"),
                rs.getString("scan_reason"), rs.getTimestamp("upload_expires_at").toInstant(),
                rs.getString("storage_version_id"), rs.getObject("upload_attempt_id", UUID.class),
                rs.getInt("version"));
    }

    private void appendEvent(UUID cvId, String eventType, Map<String, Object> payload) {
        try {
            jdbc.update("""
                    INSERT INTO outbox_event (id, aggregate_type, aggregate_id, event_type, payload,
                        schema_version, aggregate_version, created_at)
                    SELECT ?, 'CV', ?, ?, ?::jsonb, 1, version, clock_timestamp()
                    FROM cv_version WHERE id = ?
                    """, UUID.randomUUID(), cvId, eventType, json.writeValueAsString(payload), cvId);
        } catch (RuntimeException exception) {
            throw new IllegalStateException("Could not append CV outbox event", exception);
        }
    }

    private byte[] readBounded(InputStream input) {
        try (input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) >= 0) {
                if (count == 0) continue;
                if (output.size() + count > MAX_CV_BYTES) throw tooLarge();
                output.write(buffer, 0, count);
            }
            byte[] bytes = output.toByteArray();
            if (bytes.length == 0) throw unsupported("Empty CV");
            return bytes;
        } catch (IOException exception) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Could not read CV content");
        }
    }

    private boolean hasPdfSignature(byte[] bytes) {
        return bytes.length >= 5 && new String(bytes, 0, 5, StandardCharsets.US_ASCII).equals("%PDF-");
    }

    private String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String normalizeMimeType(String value) {
        if (value == null) return "";
        int semicolon = value.indexOf(';');
        return (semicolon < 0 ? value : value.substring(0, semicolon)).trim().toLowerCase(java.util.Locale.ROOT);
    }

    private IdentityAuthException tooLarge() { return new IdentityAuthException(413, "FILE_TOO_LARGE", "CV exceeds 10 MiB"); }
    private IdentityAuthException unsupported(String message) { return new IdentityAuthException(415, "UNSUPPORTED_MEDIA_TYPE", message); }
    private IdentityAuthException forbidden(String message) { return new IdentityAuthException(403, "FORBIDDEN", message); }
    private IdentityAuthException unauthorized(String message) { return new IdentityAuthException(401, "UNAUTHORIZED", message); }
    private IdentityAuthException notFound(String message) { return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", message); }
    private IdentityAuthException conflict(String code, String message) { return new IdentityAuthException(409, code, message); }

    private record CvUploadRow(UUID id, UUID candidateId, int versionNo, String originalName, String objectKey,
            Long sizeBytes, String checksumSha256, String status, String scanReason, Instant uploadExpiresAt,
            String storageVersionId, UUID uploadAttemptId, int version) {}
}
