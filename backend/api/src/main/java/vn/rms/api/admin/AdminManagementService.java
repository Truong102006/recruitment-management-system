package vn.rms.api.admin;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@Service
public class AdminManagementService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public AdminManagementService(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    static IdentityAuthException unauthorized() {
        return new IdentityAuthException(401, "UNAUTHORIZED", "Authentication required");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listUsers(SessionAuthContext actor, AdminRequests.ListQuery query) {
        requireAdmin(actor);
        return page(query, """
                SELECT u.id, u.email, u.full_name AS "fullName", u.status, u.version,
                       COALESCE(array_agg(r.role ORDER BY r.role) FILTER (WHERE r.role IS NOT NULL), '{}') AS roles
                FROM user_account u LEFT JOIN user_role r ON r.user_id = u.id
                %s GROUP BY u.id ORDER BY u.created_at DESC, u.id DESC LIMIT ? OFFSET ?
                """, "SELECT count(*) FROM user_account u %s", "u.status", "status");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listCompanies(SessionAuthContext actor, AdminRequests.ListQuery query) {
        requireAdmin(actor);
        return page(query, """
                SELECT c.id, c.name, c.tax_code AS "taxCode", c.address, c.website,
                       c.approval_status AS "approvalStatus", c.rejection_reason AS "rejectionReason", c.version
                FROM company c %s ORDER BY c.created_at DESC, c.id DESC LIMIT ? OFFSET ?
                """, "SELECT count(*) FROM company c %s", "c.approval_status", "approvalStatus");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listJobs(SessionAuthContext actor, AdminRequests.ListQuery query) {
        requireAdmin(actor);
        return page(query, """
                SELECT j.id, j.company_id AS "companyId", c.name AS "companyName", j.title, j.location,
                       j.workplace_mode AS "workplaceMode", j.status, j.version, j.close_reason AS "closeReason"
                FROM job_post j JOIN company c ON c.id = j.company_id %s
                ORDER BY j.created_at DESC, j.id DESC LIMIT ? OFFSET ?
                """, "SELECT count(*) FROM job_post j JOIN company c ON c.id = j.company_id %s",
                "j.status", "status");
    }

    @Transactional(readOnly = true)
    public Map<String, Object> company(SessionAuthContext actor, UUID id) {
        requireAdmin(actor);
        return one("""
                SELECT id, name, tax_code AS "taxCode", address, website, description,
                       approval_status AS "approvalStatus", rejection_reason AS "rejectionReason", version
                FROM company WHERE id = ?
                """, id, "Company not found");
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> eligibleOwners(SessionAuthContext actor, UUID companyId) {
        requireAdmin(actor);
        requireExists("SELECT EXISTS (SELECT 1 FROM company WHERE id = ?)", companyId, "Company not found");
        return jdbc.queryForList("""
                SELECT m.user_id AS "userId", u.full_name AS "fullName", u.email, m.role, m.active, m.version
                FROM company_membership m JOIN user_account u ON u.id = m.user_id
                WHERE m.company_id = ? AND m.active = TRUE AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                ORDER BY m.created_at ASC, m.user_id ASC
                """, companyId);
    }

    @Transactional
    public Map<String, Object> decideUser(
            SessionAuthContext actor, UUID id, AdminRequests.UserDecision decision) {
        UUID adminId = requireAdmin(actor);
        lockAdminMutation();
        lockUsers(List.of(adminId, id));
        requireAdmin(actor);
        Map<String, Object> user = one("SELECT id, status, version FROM user_account WHERE id = ?", id, "User not found");
        int currentVersion = (Integer) user.get("version");
        requireVersion(currentVersion, decision.version(), "User version mismatch");
        String oldStatus = (String) user.get("status");
        String nextStatus = decision.status();
        if (oldStatus.equals(nextStatus)) throw conflict("INVALID_STATE", "User already has this status");
        if ("LOCKED".equals(nextStatus)) {
            if (isAvailableAdmin(id) && countAvailableAdmins() <= 1)
                throw conflict("LAST_ADMIN", "Cannot lock last available ADMIN");
            int changed = jdbc.update("""
                    UPDATE user_account SET status = 'LOCKED', locked_reason = ?, version = version + 1,
                           updated_at = clock_timestamp() WHERE id = ? AND version = ?
                    """, decision.reason().trim(), id, decision.version());
            requireChanged(changed, "STALE_VERSION", "User version mismatch");
            jdbc.update("UPDATE auth_session SET revoked_at = clock_timestamp(), updated_at = clock_timestamp() WHERE user_id = ? AND revoked_at IS NULL", id);
            jdbc.update("UPDATE auth_token SET invalidated_at = clock_timestamp(), updated_at = clock_timestamp() WHERE user_id = ? AND consumed_at IS NULL AND invalidated_at IS NULL", id);
            appendOutbox("user_account", id, "user.locked", currentVersion + 1,
                    Map.of("userId", id, "reason", decision.reason().trim(), "lockedBy", adminId));
        } else {
            int changed = jdbc.update("""
                    UPDATE user_account SET status = 'ACTIVE', locked_reason = NULL, version = version + 1,
                           updated_at = clock_timestamp() WHERE id = ? AND version = ? AND status = 'LOCKED'
                    """, id, decision.version());
            requireChanged(changed, "STALE_VERSION", "User version mismatch");
        }
        audit(adminId, "users." + ("LOCKED".equals(nextStatus) ? "lock" : "unlock"), id, decision.reason());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", id);
        result.put("version", currentVersion + 1);
        if ("LOCKED".equals(nextStatus)) result.put("revocationStatus", "PENDING");
        return result;
    }

    @Transactional
    public Map<String, Object> decideCompany(
            SessionAuthContext actor, UUID id, AdminRequests.CompanyDecision decision) {
        UUID adminId = requireAdmin(actor);
        lockAdminMutation();
        lockUsers(List.of(adminId));
        requireAdmin(actor);
        one("SELECT id FROM company WHERE id = ? FOR UPDATE", id, "Company not found");
        Map<String, Object> company = one(
                "SELECT approval_status AS \"approvalStatus\", version FROM company WHERE id = ?", id, "Company not found");
        String current = (String) company.get("approvalStatus");
        int version = (Integer) company.get("version");
        requireVersion(version, decision.version(), "Company version mismatch");
        String target = decision.status();
        String action;
        if ("APPROVED".equals(target) && "SUSPENDED".equals(current)) {
            action = "unsuspend";
            target = "APPROVED";
        } else if ("APPROVED".equals(target)) action = "approve";
        else if ("REJECTED".equals(target)) action = "reject";
        else action = "suspend";
        if ("approve".equals(action) && countAvailableOwners(id) < 1)
            throw conflict("OWNER_UNAVAILABLE", "Company requires an available verified owner");
        if ("approve".equals(action) || "reject".equals(action)) requireState(current, "PENDING", "INVALID_COMPANY_STATUS");
        if ("suspend".equals(action)) requireState(current, "APPROVED", "INVALID_COMPANY_STATUS");
        if ("unsuspend".equals(action)) requireState(current, "SUSPENDED", "INVALID_COMPANY_STATUS");
        if ("reject".equals(action) && decision.reason().isBlank())
            throw badRequest("Rejection reason is required");
        String rejectionReason = "unsuspend".equals(action) || "approve".equals(action) ? null : decision.reason().trim();
        String auditReason = decision.reason().trim();
        int changed = jdbc.update("""
                UPDATE company SET approval_status = ?, rejection_reason = ?, version = version + 1,
                       updated_at = clock_timestamp() WHERE id = ? AND version = ?
                """, target, rejectionReason, id, decision.version());
        requireChanged(changed, "STALE_VERSION", "Company version mismatch");
        String eventType = "suspend".equals(action) ? "company.suspended" : "company.reviewed";
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("companyId", id);
        payload.put("status", target);
        if (rejectionReason != null) payload.put("reason", rejectionReason);
        appendOutbox("company", id, eventType, version + 1, payload);
        audit(adminId, "companies." + action, id, auditReason);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", id);
        result.put("version", version + 1);
        if ("suspend".equals(action)) result.put("revocationStatus", "PENDING");
        return result;
    }

    @Transactional
    public Map<String, Object> recoverOwner(
            SessionAuthContext actor, UUID companyId, AdminRequests.RecoverOwner request) {
        UUID adminId = requireAdmin(actor);
        lockAdminMutation();
        lockUsers(List.of(adminId, request.targetUserId()));
        requireAdmin(actor);
        Map<String, Object> company = one("SELECT id, version FROM company WHERE id = ? FOR UPDATE", companyId, "Company not found");
        requireVersion((Integer) company.get("version"), request.companyVersion(), "Company version mismatch");
        Map<String, Object> target = one("""
                SELECT m.version, m.active, u.status, u.email_verified_at
                FROM company_membership m JOIN user_account u ON u.id = m.user_id
                WHERE m.company_id = ? AND m.user_id = ? FOR UPDATE OF m
                """, companyId, request.targetUserId(), "Target member not found in company");
        if (!Boolean.TRUE.equals(target.get("active"))) throw conflict("MEMBER_INACTIVE", "Target member is inactive");
        if (!"ACTIVE".equals(target.get("status")) || target.get("email_verified_at") == null)
            throw conflict("OWNER_UNAVAILABLE", "Target account must be active and verified");
        requireVersion((Integer) target.get("version"), request.targetMemberVersion(), "Membership version mismatch");
        int memberChanged = jdbc.update("""
                UPDATE company_membership SET role = 'OWNER', active = TRUE, version = version + 1,
                       updated_at = clock_timestamp() WHERE company_id = ? AND user_id = ? AND version = ?
                """, companyId, request.targetUserId(), request.targetMemberVersion());
        requireChanged(memberChanged, "STALE_VERSION", "Membership version mismatch");
        int companyChanged = jdbc.update("UPDATE company SET version = version + 1, updated_at = clock_timestamp() WHERE id = ? AND version = ?",
                companyId, request.companyVersion());
        requireChanged(companyChanged, "STALE_VERSION", "Company version mismatch");
        appendOutbox("company", companyId, "company.membership_changed", request.companyVersion() + 1,
                Map.of("companyId", companyId, "userId", request.targetUserId(), "role", "OWNER", "active", true));
        audit(adminId, "companies.recover-owner", companyId, request.reason().trim());
        return Map.of("id", companyId, "version", request.companyVersion() + 1);
    }

    @Transactional
    public Map<String, Object> closeJob(SessionAuthContext actor, UUID jobId, AdminRequests.Mutation request) {
        UUID adminId = requireAdmin(actor);
        lockAdminMutation();
        lockUsers(List.of(adminId));
        requireAdmin(actor);
        Map<String, Object> job = one("SELECT company_id, status, version FROM job_post WHERE id = ?", jobId, "Job not found");
        UUID companyId = (UUID) job.get("company_id");
        one("SELECT id FROM company WHERE id = ? FOR UPDATE", companyId, "Company not found");
        job = one("SELECT company_id, status, version FROM job_post WHERE id = ? FOR UPDATE", jobId, "Job not found");
        if (!"PUBLISHED".equals(job.get("status"))) throw conflict("INVALID_STATE", "Only published jobs can be closed");
        int version = (Integer) job.get("version");
        requireVersion(version, request.version(), "Job version mismatch");
        int changed = jdbc.update("""
                UPDATE job_post SET status = 'CLOSED', closed_at = clock_timestamp(), close_reason = ?,
                       version = version + 1, updated_at = clock_timestamp() WHERE id = ? AND version = ?
                """, request.reason().trim(), jobId, request.version());
        requireChanged(changed, "STALE_VERSION", "Job version mismatch");
        appendOutbox("job_post", jobId, "job.closed", version + 1,
                Map.of("jobId", jobId, "companyId", companyId, "reason", request.reason().trim()));
        audit(adminId, "jobs.close", jobId, request.reason().trim());
        return Map.of("id", jobId, "version", version + 1);
    }

    @Transactional
    public Map<String, Object> securityCancelInterview(
            SessionAuthContext actor, UUID interviewId, AdminRequests.Mutation request) {
        UUID adminId = requireAdmin(actor);
        lockAdminMutation();
        lockUsers(List.of(adminId));
        requireAdmin(actor);
        Map<String, Object> interview = one("""
                SELECT id, status, access_generation AS "accessGeneration", version
                FROM interview WHERE id = ? FOR UPDATE
                """, interviewId, "Interview not found");
        int version = (Integer) interview.get("version");
        requireVersion(version, request.version(), "Interview version mismatch");
        String currentStatus = (String) interview.get("status");
        if (!"PROPOSED".equals(currentStatus) && !"CONFIRMED".equals(currentStatus)) {
            throw conflict("INVALID_STATE", "Only PROPOSED or CONFIRMED interviews can be security-cancelled");
        }
        String reason = request.reason().trim();
        int changed = jdbc.update("""
                UPDATE interview
                SET status = 'CANCELLED',
                    cancel_reason = ?,
                    cancelled_at = clock_timestamp(),
                    cancelled_by = ?,
                    room_access_state = CASE WHEN status = 'CONFIRMED' THEN 'REVOKE_PENDING' ELSE 'REVOKED' END,
                    access_generation = access_generation + 1,
                    version = version + 1,
                    updated_at = clock_timestamp()
                WHERE id = ? AND version = ? AND status IN ('PROPOSED', 'CONFIRMED')
                """, reason, adminId, interviewId, request.version());
        requireChanged(changed, "STALE_VERSION", "Interview version mismatch");
        jdbc.update("""
                UPDATE interview_reservation
                SET released_at = clock_timestamp(), release_reason = 'SECURITY_CANCELLED'
                WHERE interview_id = ? AND released_at IS NULL
                """, interviewId);
        int nextVersion = version + 1;
        appendOutbox("interview", interviewId, "interview.cancelled", nextVersion,
                Map.of("interviewId", interviewId, "reason", reason));
        if ("CONFIRMED".equals(currentStatus)) {
            int nextGeneration = ((Integer) interview.get("accessGeneration")) + 1;
            appendOutbox("interview", interviewId, "interview.room_revoke_requested", nextVersion,
                    Map.of("interviewId", interviewId, "accessGeneration", nextGeneration));
        }
        audit(adminId, "interviews.security-cancel", interviewId, reason);
        return Map.of("id", interviewId, "version", nextVersion, "revocationStatus",
                "CONFIRMED".equals(currentStatus) ? "PENDING" : "REVOKED");
    }

    private Map<String, Object> page(
            AdminRequests.ListQuery query, String itemsSql, String countSql, String statusColumn, String ignored) {
        int page = query.effectivePage();
        int limit = query.effectiveLimit();
        String where = query.status() == null || query.status().isBlank() ? "" : " WHERE " + statusColumn + " = ?";
        List<Object> parameters = new ArrayList<>();
        if (!where.isEmpty()) parameters.add(query.status());
        parameters.add(limit);
        parameters.add((page - 1) * limit);
        List<Map<String, Object>> items = jdbc.queryForList(itemsSql.formatted(where), parameters.toArray());
        for (Map<String, Object> item : items) {
            Object roles = item.get("roles");
            if (roles instanceof java.sql.Array sqlArray) {
                try {
                    item.put("roles", java.util.Arrays.asList((Object[]) sqlArray.getArray()));
                    sqlArray.free();
                } catch (java.sql.SQLException exception) {
                    throw new IllegalStateException("Could not read user roles", exception);
                }
            }
        }
        Long total = where.isEmpty()
                ? jdbc.queryForObject(countSql.formatted(""), Long.class)
                : jdbc.queryForObject(countSql.formatted(where), Long.class, query.status());
        return Map.of("items", items, "total", total == null ? 0L : total, "page", page, "limit", limit);
    }

    private UUID requireAdmin(SessionAuthContext actor) {
        if (actor == null || actor.session() == null) throw unauthorized();
        UUID actorId = actor.session().userId();
        Boolean allowed = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                  WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL AND r.role = 'ADMIN')
                """, Boolean.class, actorId);
        if (!Boolean.TRUE.equals(allowed)) throw new IdentityAuthException(403, "FORBIDDEN", "Active verified ADMIN required");
        return actorId;
    }

    private void lockAdminMutation() {
        jdbc.queryForObject("SELECT pg_advisory_xact_lock(113, 10)", Object.class);
    }

    private void lockUsers(List<UUID> ids) {
        ids.stream().distinct().sorted().forEach(id -> jdbc.query("SELECT id FROM user_account WHERE id = ? FOR UPDATE", rs -> {}, id));
    }

    private boolean isAvailableAdmin(UUID userId) {
        Boolean result = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                  WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL AND r.role = 'ADMIN')
                """, Boolean.class, userId);
        return Boolean.TRUE.equals(result);
    }

    private int countAvailableAdmins() {
        Integer count = jdbc.queryForObject("""
                SELECT count(DISTINCT u.id) FROM user_account u JOIN user_role r ON r.user_id = u.id
                WHERE u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL AND r.role = 'ADMIN'
                """, Integer.class);
        return count == null ? 0 : count;
    }

    private int countAvailableOwners(UUID companyId) {
        Integer count = jdbc.queryForObject("""
                SELECT count(*) FROM company_membership m JOIN user_account u ON u.id = m.user_id
                WHERE m.company_id = ? AND m.role = 'OWNER' AND m.active = TRUE AND u.status = 'ACTIVE'
                  AND u.email_verified_at IS NOT NULL
                """, Integer.class, companyId);
        return count == null ? 0 : count;
    }

    private void appendOutbox(String aggregateType, UUID aggregateId, String eventType, int aggregateVersion,
            Map<String, Object> payload) {
        jdbc.update("""
                INSERT INTO outbox_event (aggregate_type, aggregate_id, event_type, payload, schema_version, aggregate_version)
                VALUES (?, ?, ?, ?::jsonb, 1, ?)
                """, aggregateType, aggregateId, eventType, json.writeValueAsString(payload), aggregateVersion);
    }

    private void audit(UUID actorId, String action, UUID entityId, String reason) {
        jdbc.update("""
                INSERT INTO audit_log (actor_id, action, entity_type, entity_id, reason, trace_id)
                VALUES (?, ?, ?, ?, ?, ?)
                """, actorId, action, action.substring(0, action.indexOf('.')), entityId,
                reason == null ? null : reason.trim(), UUID.randomUUID());
    }

    private Map<String, Object> one(String sql, Object first, String message) {
        try {
            return jdbc.queryForMap(sql, first);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", message);
        }
    }

    private Map<String, Object> one(String sql, Object first, Object second, String message) {
        try {
            return jdbc.queryForMap(sql, first, second);
        } catch (org.springframework.dao.EmptyResultDataAccessException exception) {
            throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", message);
        }
    }

    private void requireExists(String sql, Object parameter, String message) {
        Boolean exists = jdbc.queryForObject(sql, Boolean.class, parameter);
        if (!Boolean.TRUE.equals(exists)) throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", message);
    }

    private void requireVersion(int actual, int expected, String message) {
        if (actual != expected) throw conflict("STALE_VERSION", message);
    }

    private void requireChanged(int count, String code, String message) {
        if (count != 1) throw conflict(code, message);
    }

    private void requireState(String actual, String expected, String code) {
        if (!expected.equals(actual)) throw conflict(code, "Invalid company transition");
    }

    private static IdentityAuthException conflict(String code, String message) {
        return new IdentityAuthException(409, code, message);
    }

    private static IdentityAuthException badRequest(String message) {
        return new IdentityAuthException(400, "VALIDATION_FAILED", message);
    }
}
