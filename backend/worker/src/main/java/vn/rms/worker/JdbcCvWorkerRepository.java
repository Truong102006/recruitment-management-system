package vn.rms.worker;

import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcCvWorkerRepository {
    private final JdbcTemplate jdbcTemplate;

    public JdbcCvWorkerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public CvScanRecord claimScan(UUID cvId, UUID leaseToken) {
        List<CvScanRecord> claimed = jdbcTemplate.query("""
                UPDATE cv_version
                SET status = 'SCANNING',
                    lease_token = ?,
                    scan_locked_until = now() + interval '5 minutes',
                    scan_attempt_count = scan_attempt_count + 1,
                    version = version + 1
                WHERE id = ?
                  AND storage_version_id IS NOT NULL
                  AND (status = 'QUARANTINED'
                    OR (status = 'SCANNING' AND scan_locked_until < now()))
                  AND (scan_next_retry_at IS NULL OR scan_next_retry_at <= now())
                RETURNING id, object_key, storage_version_id, checksum_sha256, lease_token
                """, (rs, rowNum) -> new CvScanRecord(
                rs.getObject("id", UUID.class),
                rs.getString("object_key"),
                rs.getString("storage_version_id"),
                rs.getString("checksum_sha256"),
                rs.getObject("lease_token", UUID.class)), leaseToken, cvId);
        return claimed.isEmpty() ? null : claimed.getFirst();
    }

    public boolean finishScan(CvScanRecord scan, String outcome, String reason) {
        if (!"READY".equals(outcome) && !"REJECTED".equals(outcome)
                && !"TECHNICAL_FAILURE".equals(outcome)) {
            throw new IllegalArgumentException("Unsupported CV scan outcome");
        }
        return jdbcTemplate.update("""
                UPDATE cv_version
                SET status = CASE WHEN ? = 'TECHNICAL_FAILURE' THEN 'QUARANTINED' ELSE ? END,
                    scan_reason = ?,
                    lease_token = NULL,
                    scan_locked_until = NULL,
                    scan_next_retry_at = CASE WHEN ? = 'TECHNICAL_FAILURE'
                        THEN now() + interval '5 minutes' ELSE NULL END,
                    ready_at = CASE WHEN ? = 'READY' THEN now() ELSE NULL END,
                    version = version + 1
                WHERE id = ?
                  AND lease_token = ?
                  AND status = 'SCANNING'
                  AND scan_locked_until > now()
                """, outcome, outcome, reason, outcome, outcome, scan.cvId(), scan.leaseToken()) == 1;
    }

    public List<UUID> findDueScans(int limit) {
        if (limit < 1) return List.of();
        return jdbcTemplate.queryForList("""
                SELECT id
                FROM cv_version
                WHERE storage_version_id IS NOT NULL
                  AND (status = 'QUARANTINED'
                    OR (status = 'SCANNING' AND scan_locked_until < now()))
                  AND (scan_next_retry_at IS NULL OR scan_next_retry_at <= now())
                ORDER BY COALESCE(scan_next_retry_at, created_at), id
                LIMIT ?
                """, UUID.class, limit);
    }

    public CvDeleteRecord findPendingDelete(UUID cvId) {
        List<CvDeleteRecord> rows = jdbcTemplate.query("""
                SELECT id, object_key, storage_version_id
                FROM cv_version
                WHERE id = ? AND status = 'DELETE_PENDING'
                """, (rs, rowNum) -> new CvDeleteRecord(
                rs.getObject("id", UUID.class),
                rs.getString("object_key"),
                rs.getString("storage_version_id")), cvId);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    public boolean finishDelete(CvDeleteRecord deletion) {
        return jdbcTemplate.update("""
                UPDATE cv_version
                SET status = 'DELETED', deleted_at = now(), version = version + 1
                WHERE id = ? AND status = 'DELETE_PENDING'
                  AND storage_version_id IS NOT DISTINCT FROM ?
                """, deletion.cvId(), deletion.storageVersionId()) == 1;
    }

    record CvDeleteRecord(UUID cvId, String objectKey, String storageVersionId) {
    }
}
