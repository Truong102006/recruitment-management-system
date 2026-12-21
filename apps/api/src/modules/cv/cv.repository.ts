import type { CvSelectionPort } from '../../../../../libs/contracts/backend';
import { TransactionSql } from '../../../../../libs/platform/database/sql-client';
import type { TransactionContext } from '../../../../../libs/platform/database/unit-of-work';
import { ApplicationRuleError } from '../application/rules/application-rule.error';

export interface CvRecord {
  id: string;
  candidateId: string;
  versionNo: number;
  objectKey: string;
  uploadAttemptId: string;
  status: string;
  storageVersionId: string | null;
  checksumSha256: string | null;
  uploadExpiresAt: Date;
  leaseToken: string | null;
  version: number;
}

export interface CvListItem {
  id: string;
  versionNo: number;
  originalName: string;
  sizeBytes: number;
  mimeType: string;
  status: string;
  scanReason: string | null;
  createdAt: Date;
  readyAt: Date | null;
  applicationCount: number;
  referenced: boolean;
}

export interface CvDownloadInfo {
  id: string;
  candidateId: string;
  versionNo: number;
  originalName: string;
  objectKey: string;
  storageVersionId: string | null;
  status: string;
}

export interface CvRepository extends CvSelectionPort {
  reserve(
    candidateId: string,
    cvId: string,
    attemptId: string,
    name: string,
    objectKey: string,
    tx: TransactionContext,
  ): Promise<CvRecord>;
  getOwned(candidateId: string, cvId: string, tx: TransactionContext): Promise<CvRecord>;
  getForWorker(cvId: string, tx: TransactionContext): Promise<CvRecord | null>;
  listByCandidate(candidateId: string, tx: TransactionContext): Promise<CvListItem[]>;
  findForDownload(cvId: string, tx: TransactionContext): Promise<CvDownloadInfo | null>;
  isLinkedToCompany(cvId: string, companyId: string, tx: TransactionContext): Promise<boolean>;
  quarantine(
    cvId: string,
    attemptId: string,
    storageVersionId: string,
    size: number,
    checksum: string,
    tx: TransactionContext,
  ): Promise<boolean>;
  claimScan(cvId: string, leaseToken: string, tx: TransactionContext): Promise<CvRecord | null>;
  finishScan(
    cvId: string,
    leaseToken: string,
    outcome: 'READY' | 'REJECTED' | 'TECHNICAL_FAILURE',
    reason: string | null,
    tx: TransactionContext,
  ): Promise<boolean>;
  requestDelete(candidateId: string, cvId: string, tx: TransactionContext): Promise<CvRecord>;
  finishDelete(
    cvId: string,
    storageVersionId: string | null,
    tx: TransactionContext,
  ): Promise<boolean>;
}

type DbRow = {
  id: string;
  candidate_id: string;
  version_no: number;
  object_key: string;
  upload_attempt_id: string;
  status: string;
  storage_version_id: string | null;
  checksum_sha256: string | null;
  upload_expires_at: Date;
  lease_token: string | null;
  version: number;
};
const columns = `id, candidate_id, version_no, object_key, upload_attempt_id, status,
  storage_version_id, checksum_sha256, upload_expires_at, lease_token, version`;
function map(row: DbRow): CvRecord {
  return {
    id: row.id,
    candidateId: row.candidate_id,
    versionNo: row.version_no,
    objectKey: row.object_key,
    uploadAttemptId: row.upload_attempt_id,
    status: row.status,
    storageVersionId: row.storage_version_id,
    checksumSha256: row.checksum_sha256,
    uploadExpiresAt: row.upload_expires_at,
    leaseToken: row.lease_token,
    version: row.version,
  };
}

/** The caller locks the candidate user first; all CV operations then follow that lock. */
export class PrismaCvRepository implements CvRepository {
  constructor(private readonly sql: TransactionSql) {}

  async reserve(
    candidateId: string,
    cvId: string,
    attemptId: string,
    name: string,
    objectKey: string,
    tx: TransactionContext,
  ): Promise<CvRecord> {
    const [slot] = await this.sql.query<{ active: bigint; next_no: number }>(
      tx,
      `SELECT count(*) FILTER (WHERE status <> 'DELETED') AS active,
              (coalesce(max(version_no), 0) + 1)::int AS next_no
         FROM cv_version WHERE candidate_id = $1::uuid`,
      [candidateId],
    );
    if (!slot) throw new Error('CV quota query returned no row');
    if (Number(slot.active) >= 20)
      throw new ApplicationRuleError('STATE_CONFLICT', 'CV quota reached');
    const [row] = await this.sql.query<DbRow>(
      tx,
      `INSERT INTO cv_version (id, candidate_id, version_no, original_name, object_key,
        status, upload_attempt_id, upload_expires_at)
       VALUES ($1::uuid, $2::uuid, $3, $4, $5, 'PENDING_UPLOAD', $6::uuid,
               clock_timestamp() + interval '24 hours') RETURNING ${columns}`,
      [cvId, candidateId, slot.next_no, name, objectKey, attemptId],
    );
    if (!row) throw new Error('CV reservation returned no row');
    return map(row);
  }

  async getOwned(candidateId: string, cvId: string, tx: TransactionContext): Promise<CvRecord> {
    const [row] = await this.sql.query<DbRow>(
      tx,
      `SELECT ${columns} FROM cv_version WHERE id = $1::uuid AND candidate_id = $2::uuid FOR UPDATE`,
      [cvId, candidateId],
    );
    if (!row) throw new ApplicationRuleError('RESOURCE_NOT_FOUND', 'CV not found');
    return map(row);
  }

  async getForWorker(cvId: string, tx: TransactionContext): Promise<CvRecord | null> {
    const [row] = await this.sql.query<DbRow>(
      tx,
      `SELECT ${columns} FROM cv_version WHERE id = $1::uuid FOR UPDATE`,
      [cvId],
    );
    return row ? map(row) : null;
  }

  async listByCandidate(candidateId: string, tx: TransactionContext): Promise<CvListItem[]> {
    const rows = await this.sql.query<{
      id: string;
      version_no: number;
      original_name: string;
      size_bytes: bigint | number | null;
      mime_type: string | null;
      status: string;
      scan_reason: string | null;
      created_at: Date;
      ready_at: Date | null;
      application_count: number;
      referenced: boolean;
    }>(
      tx,
      `SELECT c.id, c.version_no, c.original_name, c.size_bytes, c.mime_type,
              c.status, c.scan_reason, c.created_at, c.ready_at,
              (SELECT count(*) FROM application a
                WHERE a.candidate_id = c.candidate_id
                  AND (a.original_cv_version_id = c.id OR a.current_cv_version_id = c.id))::int AS application_count,
              (EXISTS (SELECT 1 FROM application a
                WHERE a.candidate_id = c.candidate_id
                  AND (a.original_cv_version_id = c.id OR a.current_cv_version_id = c.id))
               OR EXISTS (SELECT 1 FROM application_history h
                WHERE h.candidate_id = c.candidate_id
                  AND (h.old_cv_id = c.id OR h.new_cv_id = c.id))
               OR EXISTS (SELECT 1 FROM cv_change_request r
                WHERE r.candidate_id = c.candidate_id
                  AND (r.new_cv_id = c.id OR r.base_cv_version_id = c.id))) AS referenced
         FROM cv_version c
        WHERE c.candidate_id = $1::uuid AND c.status <> 'DELETED'
        ORDER BY c.version_no DESC, c.id DESC`,
      [candidateId],
    );
    return rows.map((row) => ({
      id: row.id,
      versionNo: row.version_no,
      originalName: row.original_name,
      sizeBytes: Number(row.size_bytes ?? 0),
      mimeType: row.mime_type ?? 'application/pdf',
      status: row.status,
      scanReason: row.scan_reason,
      createdAt: row.created_at,
      readyAt: row.ready_at,
      applicationCount: Number(row.application_count ?? 0),
      referenced: Boolean(row.referenced),
    }));
  }

  async findForDownload(cvId: string, tx: TransactionContext): Promise<CvDownloadInfo | null> {
    const [row] = await this.sql.query<{
      id: string;
      candidate_id: string;
      version_no: number;
      original_name: string;
      object_key: string;
      storage_version_id: string | null;
      status: string;
    }>(
      tx,
      `SELECT id, candidate_id, version_no, original_name, object_key, storage_version_id, status
         FROM cv_version WHERE id = $1::uuid`,
      [cvId],
    );
    if (!row) return null;
    return {
      id: row.id,
      candidateId: row.candidate_id,
      versionNo: row.version_no,
      originalName: row.original_name,
      objectKey: row.object_key,
      storageVersionId: row.storage_version_id,
      status: row.status,
    };
  }

  async isLinkedToCompany(
    cvId: string,
    companyId: string,
    tx: TransactionContext,
  ): Promise<boolean> {
    const [row] = await this.sql.query<{ linked: boolean }>(
      tx,
      `SELECT (EXISTS (
          SELECT 1 FROM application a JOIN job_post j ON j.id = a.job_id
           WHERE j.company_id = $2::uuid
             AND (a.original_cv_version_id = $1::uuid OR a.current_cv_version_id = $1::uuid)
        ) OR EXISTS (
          SELECT 1 FROM cv_change_request r
            JOIN application a ON a.id = r.application_id
            JOIN job_post j ON j.id = a.job_id
           WHERE j.company_id = $2::uuid
             AND (r.new_cv_id = $1::uuid OR r.base_cv_version_id = $1::uuid)
        )) AS linked`,
      [cvId, companyId],
    );
    return Boolean(row?.linked);
  }

  async quarantine(
    cvId: string,
    attemptId: string,
    storageVersionId: string,
    size: number,
    checksum: string,
    tx: TransactionContext,
  ): Promise<boolean> {
    const rows = await this.sql.query<{ id: string }>(
      tx,
      `UPDATE cv_version SET status = 'QUARANTINED', storage_version_id = $3,
        size_bytes = $4, mime_type = 'application/pdf', checksum_sha256 = $5, version = version + 1
       WHERE id = $1::uuid AND upload_attempt_id = $2::uuid AND status = 'PENDING_UPLOAD'
         AND upload_expires_at > clock_timestamp() RETURNING id`,
      [cvId, attemptId, storageVersionId, size, checksum],
    );
    return rows.length === 1;
  }

  async claimScan(
    cvId: string,
    leaseToken: string,
    tx: TransactionContext,
  ): Promise<CvRecord | null> {
    const [row] = await this.sql.query<DbRow>(
      tx,
      `UPDATE cv_version SET status = 'SCANNING', lease_token = $2::uuid,
         scan_locked_until = clock_timestamp() + interval '5 minutes',
         scan_attempt_count = scan_attempt_count + 1, version = version + 1
       WHERE id = $1::uuid AND storage_version_id IS NOT NULL
         AND (status = 'QUARANTINED' OR
           (status = 'SCANNING' AND scan_locked_until < clock_timestamp()))
         AND (scan_next_retry_at IS NULL OR scan_next_retry_at <= clock_timestamp())
       RETURNING ${columns}`,
      [cvId, leaseToken],
    );
    return row ? map(row) : null;
  }

  async finishScan(
    cvId: string,
    leaseToken: string,
    outcome: 'READY' | 'REJECTED' | 'TECHNICAL_FAILURE',
    reason: string | null,
    tx: TransactionContext,
  ): Promise<boolean> {
    const rows = await this.sql.query<{ id: string }>(
      tx,
      `UPDATE cv_version SET status = CASE WHEN $3 = 'TECHNICAL_FAILURE' THEN 'QUARANTINED' ELSE $3 END,
         scan_reason = $4, lease_token = NULL, scan_locked_until = NULL,
         scan_next_retry_at = CASE WHEN $3 = 'TECHNICAL_FAILURE'
           THEN clock_timestamp() + interval '5 minutes' ELSE NULL END,
         ready_at = CASE WHEN $3 = 'READY' THEN clock_timestamp() ELSE NULL END,
         version = version + 1
       WHERE id = $1::uuid AND lease_token = $2::uuid AND status = 'SCANNING'
         AND scan_locked_until > clock_timestamp() RETURNING id`,
      [cvId, leaseToken, outcome, reason],
    );
    return rows.length === 1;
  }

  async requireReady(candidateId: string, cvId: string, tx: TransactionContext) {
    const cv = await this.getOwned(candidateId, cvId, tx);
    if (cv.status !== 'READY' || !cv.storageVersionId || !cv.checksumSha256)
      throw new ApplicationRuleError('STATE_CONFLICT', 'CV is not ready');
    return {
      cvId: cv.id,
      candidateId,
      storageVersionId: cv.storageVersionId,
      checksumSha256: cv.checksumSha256,
    };
  }

  async requestDelete(
    candidateId: string,
    cvId: string,
    tx: TransactionContext,
  ): Promise<CvRecord> {
    const cv = await this.getOwned(candidateId, cvId, tx);
    if (!['READY', 'REJECTED', 'QUARANTINED'].includes(cv.status))
      throw new ApplicationRuleError('STATE_CONFLICT', 'CV cannot be deleted in this state');
    const [refs] = await this.sql.query<{ used: boolean }>(
      tx,
      `SELECT EXISTS (SELECT 1 FROM application WHERE candidate_id = $1::uuid
        AND (original_cv_version_id = $2::uuid OR current_cv_version_id = $2::uuid))
       OR EXISTS (SELECT 1 FROM application_history WHERE candidate_id = $1::uuid
        AND (old_cv_id = $2::uuid OR new_cv_id = $2::uuid))
       OR EXISTS (SELECT 1 FROM cv_change_request WHERE candidate_id = $1::uuid
        AND (new_cv_id = $2::uuid OR base_cv_version_id = $2::uuid)) AS used`,
      [candidateId, cvId],
    );
    if (!refs) throw new Error('CV reference query returned no row');
    if (refs.used) throw new ApplicationRuleError('STATE_CONFLICT', 'CV is referenced');
    await this.sql.query(
      tx,
      `UPDATE cv_version SET status = 'DELETE_PENDING', delete_requested_at = clock_timestamp(),
        version = version + 1 WHERE id = $1::uuid`,
      [cvId],
    );
    return cv;
  }

  async finishDelete(
    cvId: string,
    storageVersionId: string | null,
    tx: TransactionContext,
  ): Promise<boolean> {
    const rows = await this.sql.query<{ id: string }>(
      tx,
      `UPDATE cv_version SET status = 'DELETED', deleted_at = clock_timestamp(), version = version + 1
       WHERE id = $1::uuid AND status = 'DELETE_PENDING'
         AND storage_version_id IS NOT DISTINCT FROM $2 RETURNING id`,
      [cvId, storageVersionId],
    );
    return rows.length === 1;
  }
}
