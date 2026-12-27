package vn.rms.adapters.application;

import java.sql.Array;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.application.ApplicationException;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationModels.ApplicationView;
import vn.rms.core.application.ApplicationModels.CandidateAccount;
import vn.rms.core.application.ApplicationModels.CandidateSnapshot;
import vn.rms.core.application.ApplicationModels.CvChangeRequest;
import vn.rms.core.application.ApplicationModels.HistoryView;
import vn.rms.core.application.ApplicationModels.IdempotencyClaim;
import vn.rms.core.application.ApplicationModels.Meta;
import vn.rms.core.application.ApplicationModels.Page;
import vn.rms.core.application.ApplicationModels.PendingCvChange;
import vn.rms.core.application.ApplicationModels.RecruiterGrant;
import vn.rms.core.application.ApplicationModels.SubmissionContext;
import vn.rms.core.application.ApplicationRepository;

@Repository
public class JdbcApplicationRepository implements ApplicationRepository {
    private static final String VIEW_COLUMNS = "a.id, a.job_id, a.status, a.version, a.original_cv_version_id, "
            + "a.current_cv_version_id, a.candidate_snapshot, a.cover_letter, a.submitted_at, a.updated_at, "
            + "a.result_message, a.result_published_at";

    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public JdbcApplicationRepository(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Override
    public Optional<CandidateAccount> findCandidate(UUID userId, boolean lock) {
        String sql = """
                SELECT u.id, u.full_name, u.email, u.status, u.email_verified_at, cp.user_id IS NOT NULL AS profile_exists,
                       cp.phone, cp.headline,
                       EXISTS (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'CANDIDATE') AS candidate_role
                FROM user_account u LEFT JOIN candidate_profile cp ON cp.user_id = u.id
                WHERE u.id = ?
                """ + (lock ? " FOR UPDATE OF u" : "");
        List<CandidateAccount> rows = jdbc.query(sql, (rs, row) -> new CandidateAccount(
                rs.getObject("id", UUID.class), rs.getString("full_name"), rs.getString("email"),
                rs.getString("status"), instant(rs, "email_verified_at"), rs.getBoolean("candidate_role"),
                rs.getBoolean("profile_exists"), rs.getString("phone"), rs.getString("headline")), userId);
        return rows.stream().findFirst();
    }

    @Override
    public RecruiterGrant requireRecruiter(UUID userId, UUID companyId, boolean lock) {
        String accountSql = "SELECT status, email_verified_at FROM user_account WHERE id = ?"
                + (lock ? " FOR UPDATE" : "");
        Map<String, Object> account = oneMap(accountSql, userId)
                .orElseThrow(() -> ApplicationException.notFound("User not found"));
        if (!"ACTIVE".equals(account.get("status")) || account.get("email_verified_at") == null) {
            throw ApplicationException.forbidden("Active verified account required");
        }

        String companySql = "SELECT approval_status FROM company WHERE id = ?" + (lock ? " FOR UPDATE" : "");
        Map<String, Object> company = oneMap(companySql, companyId)
                .orElseThrow(() -> ApplicationException.notFound("Company not found"));
        if (!"APPROVED".equals(company.get("approval_status"))) {
            throw ApplicationException.forbidden("Company is not approved for recruiting");
        }

        String membershipSql = "SELECT role, permissions, active FROM company_membership "
                + "WHERE company_id = ? AND user_id = ?" + (lock ? " FOR UPDATE" : "");
        List<Map<String, Object>> memberships = jdbc.queryForList(membershipSql, companyId, userId);
        if (memberships.isEmpty()) throw ApplicationException.notFound("Company not found");
        Map<String, Object> membership = memberships.getFirst();
        List<String> permissions = stringArray((Array) membership.get("permissions"));
        String role = (String) membership.get("role");
        if (!Boolean.TRUE.equals(membership.get("active"))) {
            throw ApplicationException.forbidden("Membership is inactive");
        }
        if (!"OWNER".equals(role) && !"RECRUITER".equals(role) && !permissions.contains("RECRUITER")) {
            throw ApplicationException.forbidden("Recruiter permission required");
        }
        Integer owners = jdbc.queryForObject("""
                SELECT count(*) FROM company_membership m JOIN user_account u ON u.id = m.user_id
                WHERE m.company_id = ? AND m.role = 'OWNER' AND m.active = TRUE
                  AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                """, Integer.class, companyId);
        if (owners == null || owners < 1) throw ApplicationException.forbidden("No active owner available");
        return new RecruiterGrant(companyId, "OWNER".equals(role) ? "OWNER" : "RECRUITER");
    }

    @Override
    public SubmissionContext lockSubmissionJob(UUID jobId, UUID candidateId) {
        UUID initialCompany = jdbc.query("SELECT company_id FROM job_post WHERE id = ?",
                (rs, row) -> rs.getObject("company_id", UUID.class), jobId).stream().findFirst()
                .orElseThrow(() -> ApplicationException.notFound("Job post not found"));
        Map<String, Object> company = oneMap("SELECT approval_status FROM company WHERE id = ? FOR UPDATE", initialCompany)
                .orElseThrow(() -> ApplicationException.notFound("Company not found"));
        List<Map<String, Object>> jobs = jdbc.queryForList("""
                SELECT id, company_id, status, deadline, deadline > clock_timestamp() AS deadline_open
                FROM job_post WHERE id = ? FOR UPDATE
                """, jobId);
        if (jobs.isEmpty()) throw ApplicationException.notFound("Job post not found");
        Map<String, Object> job = jobs.getFirst();
        UUID companyId = (UUID) job.get("company_id");
        if (!initialCompany.equals(companyId)) throw ApplicationException.notFound("Job post not found");
        if (!"APPROVED".equals(company.get("approval_status"))) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Company is not approved for recruiting");
        }
        Integer ownerCount = jdbc.queryForObject("""
                SELECT count(*) FROM company_membership m JOIN user_account u ON u.id = m.user_id
                WHERE m.company_id = ? AND m.role = 'OWNER' AND m.active = TRUE
                  AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                """, Integer.class, companyId);
        if (ownerCount == null || ownerCount < 1) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Company has no active owner");
        }
        Boolean member = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM company_membership WHERE company_id = ? AND user_id = ? AND active = TRUE)
                """, Boolean.class, companyId, candidateId);
        if (Boolean.TRUE.equals(member)) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Company members cannot apply to jobs within their own company");
        }
        if (!"PUBLISHED".equals(job.get("status"))) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Job is not accepting applications");
        }
        if (job.get("deadline") == null || !Boolean.TRUE.equals(job.get("deadline_open"))) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Job deadline has passed or is missing");
        }
        return new SubmissionContext(jobId, companyId);
    }

    @Override
    public void requireReadyCv(UUID candidateId, UUID cvId, boolean lock) {
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT status, storage_version_id, checksum_sha256 "
                + "FROM cv_version WHERE id = ? AND candidate_id = ?" + (lock ? " FOR UPDATE" : ""), cvId, candidateId);
        if (rows.isEmpty()) throw ApplicationException.notFound("CV was not found");
        Map<String, Object> cv = rows.getFirst();
        if (!"READY".equals(cv.get("status")) || cv.get("storage_version_id") == null
                || cv.get("checksum_sha256") == null) {
            throw ApplicationException.conflict("STATE_CONFLICT", "CV is not ready");
        }
    }

    @Override
    public boolean candidateProfileExists(UUID candidateId) {
        Boolean exists = jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM candidate_profile WHERE user_id = ?)",
                Boolean.class, candidateId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public Page<ApplicationView> listCandidate(UUID candidateId, int page, int pageSize) {
        Long total = jdbc.queryForObject("SELECT count(*) FROM application WHERE candidate_id = ?", Long.class, candidateId);
        List<ApplicationView> data = jdbc.query("SELECT " + VIEW_COLUMNS + " FROM application a "
                        + "WHERE a.candidate_id = ? ORDER BY a.submitted_at DESC, a.id DESC LIMIT ? OFFSET ?",
                viewMapper(), candidateId, pageSize, (page - 1) * pageSize);
        return new Page<>(data, new Meta(page, pageSize, total == null ? 0L : total));
    }

    @Override
    public Page<ApplicationView> listCompany(UUID companyId, int page, int pageSize, UUID jobId,
            String status, String query) {
        List<String> clauses = new ArrayList<>(List.of("j.company_id = ?"));
        List<Object> args = new ArrayList<>(List.of(companyId));
        if (jobId != null) {
            clauses.add("a.job_id = ?");
            args.add(jobId);
        }
        if (status != null) {
            clauses.add("a.status = ?");
            args.add(status);
        }
        String trimmed = query == null ? null : query.trim();
        if (trimmed != null && !trimmed.isEmpty()) {
            String escaped = trimmed.replace("!", "!!").replace("%", "!%").replace("_", "!_");
            clauses.add("(a.candidate_snapshot->>'name' ILIKE ? ESCAPE '!' OR "
                    + "a.candidate_snapshot->>'email' ILIKE ? ESCAPE '!' OR "
                    + "coalesce(a.candidate_snapshot->>'headline', '') ILIKE ? ESCAPE '!')");
            String like = "%" + escaped + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        String where = String.join(" AND ", clauses);
        Long total = jdbc.queryForObject("SELECT count(*) FROM application a JOIN job_post j ON j.id = a.job_id WHERE " + where,
                Long.class, args.toArray());
        args.add(pageSize);
        args.add((page - 1) * pageSize);
        List<ApplicationView> data = jdbc.query("SELECT " + VIEW_COLUMNS + " FROM application a "
                        + "JOIN job_post j ON j.id = a.job_id WHERE " + where
                        + " ORDER BY a.submitted_at DESC, a.id DESC LIMIT ? OFFSET ?",
                viewMapper(), args.toArray());
        return new Page<>(data, new Meta(page, pageSize, total == null ? 0L : total));
    }

    @Override
    public Optional<ApplicationScope> scope(UUID applicationId, boolean lock) {
        String sql = "SELECT a.id, a.candidate_id, a.job_id, j.company_id, a.status, a.version, "
                + "a.original_cv_version_id, a.current_cv_version_id FROM application a "
                + "JOIN job_post j ON j.id = a.job_id WHERE a.id = ?" + (lock ? " FOR UPDATE OF a" : "");
        List<ApplicationScope> rows = jdbc.query(sql, (rs, row) -> new ApplicationScope(
                rs.getObject("id", UUID.class), rs.getObject("candidate_id", UUID.class),
                rs.getObject("job_id", UUID.class), rs.getObject("company_id", UUID.class),
                rs.getString("status"), rs.getInt("version"), rs.getObject("original_cv_version_id", UUID.class),
                rs.getObject("current_cv_version_id", UUID.class)), applicationId);
        return rows.stream().findFirst();
    }

    @Override
    public Optional<ApplicationView> one(UUID applicationId) {
        List<ApplicationView> rows = jdbc.query("SELECT " + VIEW_COLUMNS + " FROM application a WHERE a.id = ?",
                viewMapper(), applicationId);
        return rows.stream().findFirst();
    }

    @Override
    public List<HistoryView> history(UUID applicationId) {
        return jdbc.query("""
                SELECT id, event_type, from_status, to_status, old_cv_id, new_cv_id,
                       public_message, created_at, aggregate_version
                FROM application_history WHERE application_id = ? ORDER BY created_at, id
                """, (rs, row) -> new HistoryView(rs.getObject("id", UUID.class), rs.getString("event_type"),
                rs.getString("from_status"), rs.getString("to_status"), rs.getObject("old_cv_id", UUID.class),
                rs.getObject("new_cv_id", UUID.class), rs.getString("public_message"), instant(rs, "created_at"),
                rs.getInt("aggregate_version")), applicationId);
    }

    @Override
    public Optional<PendingCvChange> pendingCvChange(UUID applicationId) {
        List<PendingCvChange> rows = jdbc.query("""
                SELECT r.id, r.version, r.new_cv_id, c.original_name, r.requested_at
                FROM cv_change_request r LEFT JOIN cv_version c ON c.id = r.new_cv_id
                WHERE r.application_id = ? AND r.status = 'PENDING'
                ORDER BY r.requested_at DESC, r.id DESC LIMIT 1
                """, (rs, row) -> new PendingCvChange(rs.getObject("id", UUID.class), rs.getInt("version"),
                rs.getObject("new_cv_id", UUID.class), rs.getString("original_name"), instant(rs, "requested_at")),
                applicationId);
        return rows.stream().findFirst();
    }

    @Override
    public Optional<CvChangeRequest> findCvRequest(UUID requestId, boolean lock) {
        String sql = "SELECT id, application_id, candidate_id, new_cv_id, base_cv_version_id, status, version "
                + "FROM cv_change_request WHERE id = ?" + (lock ? " FOR UPDATE" : "");
        return jdbc.query(sql, this::cvRequestMapper, requestId).stream().findFirst();
    }

    @Override
    public Optional<CvChangeRequest> pendingCvRequest(UUID applicationId, boolean lock) {
        String sql = "SELECT id, application_id, candidate_id, new_cv_id, base_cv_version_id, status, version "
                + "FROM cv_change_request WHERE application_id = ? AND status = 'PENDING'"
                + (lock ? " FOR UPDATE" : "");
        return jdbc.query(sql, this::cvRequestMapper, applicationId).stream().findFirst();
    }

    @Override
    public IdempotencyClaim claimIdempotency(UUID userId, String operation, String key, String requestHash) {
        int inserted = jdbc.update("""
                INSERT INTO idempotency_record (id, user_id, operation, key, request_hash, status, created_at, expires_at)
                VALUES (?, ?, ?, ?, ?, 'PROCESSING', clock_timestamp(), clock_timestamp() + interval '24 hours')
                ON CONFLICT (user_id, operation, key) DO NOTHING
                """, UUID.randomUUID(), userId, operation, key, requestHash);
        if (inserted == 1) return new IdempotencyClaim("claimed", null, null);
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT request_hash, status, resource_id, response_code FROM idempotency_record
                WHERE user_id = ? AND operation = ? AND key = ?
                """, userId, operation, key);
        if (rows.isEmpty()) throw ApplicationException.conflict("CLAIM_LOST", "Idempotency claim was lost");
        Map<String, Object> row = rows.getFirst();
        if (!requestHash.equals(String.valueOf(row.get("request_hash")).trim())) {
            return new IdempotencyClaim("conflict", null, null);
        }
        if ("PROCESSING".equals(row.get("status"))) return new IdempotencyClaim("in_progress", null, null);
        if ("COMPLETED".equals(row.get("status")) && row.get("resource_id") != null && row.get("response_code") != null) {
            return new IdempotencyClaim("replay", (UUID) row.get("resource_id"), ((Number) row.get("response_code")).intValue());
        }
        throw ApplicationException.conflict("CLAIM_LOST", "Idempotency claim was lost");
    }

    @Override
    public void completeIdempotency(UUID userId, String operation, String key, String requestHash,
            UUID resourceId, int responseCode) {
        int changed = jdbc.update("""
                UPDATE idempotency_record SET status = 'COMPLETED', resource_id = ?, response_code = ?,
                    completed_at = clock_timestamp()
                WHERE user_id = ? AND operation = ? AND key = ? AND request_hash = ? AND status = 'PROCESSING'
                """, resourceId, responseCode, userId, operation, key, requestHash);
        if (changed != 1) throw ApplicationException.conflict("CLAIM_LOST", "Idempotency claim was lost");
    }

    @Override
    public void createSubmitted(UUID applicationId, UUID jobId, UUID candidateId, UUID cvId,
            CandidateSnapshot snapshot, String coverLetter) {
        try {
            jdbc.update("""
                    INSERT INTO application (id, job_id, candidate_id, original_cv_version_id, current_cv_version_id,
                        candidate_snapshot, status, cover_letter, submitted_at, updated_at, version)
                    VALUES (?, ?, ?, ?, ?, ?::jsonb, 'SUBMITTED', ?, clock_timestamp(), clock_timestamp(), 0)
                    """, applicationId, jobId, candidateId, cvId, cvId, writeJson(snapshot), coverLetter);
        } catch (DuplicateKeyException duplicate) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Candidate has already applied to this job");
        }
    }

    @Override
    public void appendHistory(UUID applicationId, UUID candidateId, UUID actorId, String actorType,
            String eventType, String fromStatus, String toStatus, UUID oldCvId, UUID newCvId,
            String reason, String publicMessage, int aggregateVersion) {
        jdbc.update("""
                INSERT INTO application_history (id, application_id, candidate_id, actor_id, actor_type, event_type,
                    from_status, to_status, old_cv_id, new_cv_id, reason, public_message, created_at, aggregate_version)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, clock_timestamp(), ?)
                """, UUID.randomUUID(), applicationId, candidateId, actorId, actorType, eventType,
                fromStatus, toStatus, oldCvId, newCvId, reason, publicMessage, aggregateVersion);
    }

    @Override
    public void appendEvent(String aggregateType, UUID aggregateId, String eventType,
            int aggregateVersion, Object payload) {
        jdbc.update("""
                INSERT INTO outbox_event (id, aggregate_type, aggregate_id, event_type, payload,
                    schema_version, aggregate_version)
                VALUES (?, ?, ?, ?, ?::jsonb, 1, ?)
                """, UUID.randomUUID(), aggregateType, aggregateId, eventType, writeJson(payload), aggregateVersion);
    }

    @Override
    public void createCvChangeRequest(UUID requestId, UUID applicationId, UUID candidateId, UUID newCvId,
            UUID baseCvId, int applicationVersion) {
        jdbc.update("""
                INSERT INTO cv_change_request (id, application_id, candidate_id, new_cv_id, base_cv_version_id,
                    application_version_at_request, status)
                VALUES (?, ?, ?, ?, ?, ?, 'PENDING')
                """, requestId, applicationId, candidateId, newCvId, baseCvId, applicationVersion);
    }

    @Override
    public void replaceCv(UUID applicationId, int version, UUID oldCvId, UUID newCvId) {
        int changed = jdbc.update("""
                UPDATE application SET current_cv_version_id = ?, version = version + 1, updated_at = clock_timestamp()
                WHERE id = ? AND version = ? AND current_cv_version_id = ? AND status IN ('SUBMITTED', 'SCREENING')
                """, newCvId, applicationId, version, oldCvId);
        requireOne(changed);
    }

    @Override
    public void decideCvChangeRequest(UUID requestId, int version, String decision, UUID reviewerId, String reason) {
        int changed = jdbc.update("""
                UPDATE cv_change_request SET status = ?, reviewed_by = ?, reviewed_at = clock_timestamp(),
                    reason = ?, version = version + 1
                WHERE id = ? AND version = ? AND status = 'PENDING'
                """, decision, reviewerId, reason, requestId, version);
        requireOne(changed);
    }

    @Override
    public void cancelPendingCv(UUID applicationId) {
        jdbc.update("""
                UPDATE cv_change_request SET status = 'CANCELLED', cancelled_at = clock_timestamp(),
                    reason = 'Application left screening', version = version + 1
                WHERE application_id = ? AND status = 'PENDING'
                """, applicationId);
    }

    @Override
    public boolean readyForHire(UUID applicationId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM interview WHERE application_id = ? AND status = 'COMPLETED')
                AND NOT EXISTS (
                    SELECT 1 FROM interview i WHERE i.application_id = ?
                    AND (i.status IN ('PROPOSED', 'CONFIRMED') OR (i.status = 'COMPLETED' AND EXISTS (
                        SELECT 1 FROM interview_participant p WHERE p.interview_id = i.id
                            AND p.participant_role = 'INTERVIEWER' AND p.attendance = 'ATTENDED'
                            AND NOT EXISTS (SELECT 1 FROM evaluation e WHERE e.interview_id = i.id
                                AND e.interviewer_id = p.user_id)
                    )))
                )
                """, Boolean.class, applicationId, applicationId));
    }

    @Override
    public boolean hasConfirmedInterview(UUID applicationId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM interview WHERE application_id = ? AND status = 'CONFIRMED')
                """, Boolean.class, applicationId));
    }

    @Override
    public void publishResult(UUID applicationId, int version, String result, String message) {
        requireOne(jdbc.update("""
                UPDATE application SET status = ?, result_message = ?, result_published_at = clock_timestamp(),
                    version = version + 1, updated_at = clock_timestamp()
                WHERE id = ? AND version = ? AND result_published_at IS NULL
                """, result, message, applicationId, version));
    }

    @Override
    public void changeStatus(UUID applicationId, int version, String fromStatus, String toStatus) {
        int changed = jdbc.update("""
                UPDATE application SET status = ?, version = version + 1, updated_at = clock_timestamp()
                WHERE id = ? AND version = ? AND status = ?
                """, toStatus, applicationId, version, fromStatus);
        requireOne(changed);
    }

    @Override
    public List<UUID> interviewUserIds(UUID applicationId) {
        return jdbc.query("""
                SELECT DISTINCT ip.user_id FROM interview i
                JOIN interview_participant ip ON ip.interview_id = i.id
                WHERE i.application_id = ? ORDER BY ip.user_id
                """, (rs, row) -> rs.getObject("user_id", UUID.class), applicationId);
    }

    @Override
    public void lockUsers(List<UUID> userIds) {
        userIds.stream().distinct().sorted(Comparator.comparing(UUID::toString)).forEach(id -> {
            List<UUID> rows = jdbc.query("SELECT id FROM user_account WHERE id = ? FOR UPDATE",
                    (rs, row) -> rs.getObject("id", UUID.class), id);
            if (rows.isEmpty()) throw ApplicationException.notFound("User not found");
        });
    }

    @Override
    public void lockCompany(UUID companyId) {
        List<UUID> rows = jdbc.query("SELECT id FROM company WHERE id = ? FOR UPDATE",
                (rs, row) -> rs.getObject("id", UUID.class), companyId);
        if (rows.isEmpty()) throw ApplicationException.notFound("Company not found");
    }

    @Override
    public String requireCompanyApproved(UUID companyId) {
        List<String> statuses = jdbc.query("SELECT approval_status FROM company WHERE id = ?",
                (rs, row) -> rs.getString("approval_status"), companyId);
        if (statuses.isEmpty()) throw ApplicationException.notFound("Company not found");
        return statuses.getFirst();
    }

    @Override
    public void cancelOpenInterviews(UUID applicationId, UUID actorId, String reason) {
        List<InterviewToCancel> interviews = jdbc.query("""
                SELECT id, version, status, access_generation FROM interview
                WHERE application_id = ? AND status IN ('PROPOSED', 'CONFIRMED') ORDER BY id FOR UPDATE
                """, (rs, row) -> new InterviewToCancel(rs.getObject("id", UUID.class), rs.getInt("version"),
                rs.getString("status"), rs.getInt("access_generation")), applicationId);
        for (InterviewToCancel interview : interviews) {
            int changed = jdbc.update("""
                    UPDATE interview SET status = 'CANCELLED', cancel_reason = ?, cancelled_at = clock_timestamp(),
                        cancelled_by = ?, room_access_state = CASE WHEN status = 'CONFIRMED' THEN 'REVOKE_PENDING' ELSE 'REVOKED' END,
                        access_generation = access_generation + 1, version = version + 1, updated_at = clock_timestamp()
                    WHERE id = ? AND version = ? AND status IN ('PROPOSED', 'CONFIRMED')
                    """, reason, actorId, interview.id(), interview.version());
            if (changed != 1) throw ApplicationException.conflict("VERSION_CONFLICT", "Interview changed concurrently");
            jdbc.update("""
                    UPDATE interview_reservation SET released_at = clock_timestamp(), release_reason = ?
                    WHERE interview_id = ? AND released_at IS NULL
                    """, reason, interview.id());
            appendEvent("INTERVIEW", interview.id(), "interview.cancelled", interview.version() + 1,
                    Map.of("interviewId", interview.id(), "applicationId", applicationId,
                            "reason", reason, "cancelledBy", actorId));
            if ("CONFIRMED".equals(interview.status())) {
                appendEvent("INTERVIEW", interview.id(), "interview.room_revoke_requested", interview.version() + 1,
                        Map.of("interviewId", interview.id(), "accessGeneration", interview.accessGeneration(),
                                "reason", reason));
            }
        }
    }

    private Optional<Map<String, Object>> oneMap(String sql, Object... args) {
        List<Map<String, Object>> rows = jdbc.queryForList(sql, args);
        return rows.stream().findFirst();
    }

    private RowMapper<ApplicationView> viewMapper() {
        return (rs, row) -> new ApplicationView(rs.getObject("id", UUID.class), rs.getObject("job_id", UUID.class),
                rs.getString("status"), rs.getInt("version"), rs.getObject("original_cv_version_id", UUID.class),
                rs.getObject("current_cv_version_id", UUID.class), readSnapshot(rs.getString("candidate_snapshot")),
                rs.getString("cover_letter"), instant(rs, "submitted_at"), instant(rs, "updated_at"),
                rs.getString("result_message"), instant(rs, "result_published_at"));
    }

    private CvChangeRequest cvRequestMapper(ResultSet rs, int row) throws SQLException {
        return new CvChangeRequest(rs.getObject("id", UUID.class), rs.getObject("application_id", UUID.class),
                rs.getObject("candidate_id", UUID.class), rs.getObject("new_cv_id", UUID.class),
                rs.getObject("base_cv_version_id", UUID.class), rs.getString("status"), rs.getInt("version"));
    }

    private CandidateSnapshot readSnapshot(String value) {
        try {
            return json.readValue(value, CandidateSnapshot.class);
        } catch (Exception failure) {
            throw new IllegalStateException("Stored application snapshot is invalid", failure);
        }
    }

    private String writeJson(Object value) {
        try {
            return json.writeValueAsString(value);
        } catch (Exception failure) {
            throw new IllegalStateException("Could not serialize application event", failure);
        }
    }

    private List<String> stringArray(Array value) {
        if (value == null) return List.of();
        try {
            Object raw = value.getArray();
            if (raw instanceof String[] strings) return List.of(strings);
            if (raw instanceof Object[] values) {
                List<String> result = new ArrayList<>();
                for (Object item : values) result.add(String.valueOf(item));
                return result;
            }
            return List.of();
        } catch (SQLException failure) {
            throw new IllegalStateException("Could not read membership permissions", failure);
        }
    }

    private Instant instant(ResultSet rs, String column) throws SQLException {
        Object value = rs.getObject(column);
        if (value == null) return null;
        if (value instanceof OffsetDateTime offsetDateTime) return offsetDateTime.toInstant();
        if (value instanceof Timestamp timestamp) return timestamp.toInstant();
        if (value instanceof Instant instant) return instant;
        throw new IllegalStateException("Unexpected timestamp type for " + column);
    }

    private void requireOne(int changed) {
        if (changed != 1) throw ApplicationException.conflict("VERSION_CONFLICT", "Application changed concurrently");
    }

    private record InterviewToCancel(UUID id, int version, String status, int accessGeneration) {
    }
}
