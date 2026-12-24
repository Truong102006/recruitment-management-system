package vn.rms.api.candidate;

import java.text.Normalizer;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@Service
public class CandidateManagementService {
    private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public CandidateManagementService(JdbcTemplate jdbc, ObjectMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getProfile(SessionAuthContext session) {
        UUID candidateId = requireCandidate(session, false);
        return profile(candidateId);
    }

    @Transactional
    public Map<String, Object> patchProfile(SessionAuthContext session, CandidateProfilePatchRequest request) {
        UUID candidateId = requireCandidate(session, true);
        if (request == null || request.getVersion() == null) {
            throw badRequest("Profile version is required");
        }
        if (!request.unknownFields().isEmpty()) {
            throw badRequest("Unknown profile field");
        }
        String name = request.nameProvided() ? requiredText(request.getName(), 120, "Name is required") : null;
        String phone = request.phoneProvided() ? optionalText(request.getPhone(), 20) : null;
        String headline = request.headlineProvided() ? optionalText(request.getHeadline(), 160) : null;
        String summary = request.summaryProvided() ? optionalText(request.getSummary(), 3000) : null;
        String location = request.locationProvided() ? optionalText(request.getLocation(), 160) : null;
        List<UUID> skillIds = request.skillIdsProvided() ? normalizeSkills(request.getSkillIds()) : null;

        Map<String, Object> current = profileRow(candidateId, true);
        int version = ((Number) current.get("version")).intValue();
        if (version != request.getVersion()) throw conflict("VERSION_CONFLICT", "Candidate profile version changed");
        if (skillIds != null) assertActiveSkills(skillIds);

        String nextName = name == null ? (String) current.get("name") : name;
        if (name != null) {
            int changed = jdbc.update("""
                    UPDATE user_account SET full_name = ?, version = version + 1, updated_at = clock_timestamp()
                    WHERE id = ? AND status = 'ACTIVE' AND email_verified_at IS NOT NULL
                    """, name, candidateId);
            if (changed != 1) throw forbidden("Active, verified candidate required");
        }

        String nextPhone = request.phoneProvided() ? phone : (String) current.get("phone");
        String nextHeadline = request.headlineProvided() ? headline : (String) current.get("headline");
        String nextSummary = request.summaryProvided() ? summary : (String) current.get("summary");
        String nextLocation = request.locationProvided() ? location : (String) current.get("location");
        int changed = jdbc.update("""
                UPDATE candidate_profile
                SET phone = ?, headline = ?, summary = ?, location = ?, version = version + 1,
                    updated_at = clock_timestamp()
                WHERE user_id = ? AND version = ?
                """, nextPhone, nextHeadline, nextSummary, nextLocation, candidateId, version);
        if (changed != 1) throw conflict("VERSION_CONFLICT", "Candidate profile version changed");
        if (skillIds != null) replaceSkills(candidateId, skillIds);
        appendOutbox("candidate", candidateId, "candidate.profile_updated", version + 1,
                Map.of("candidateId", candidateId));
        return profile(candidateId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listSavedJobs(SessionAuthContext session, int page, int pageSize) {
        UUID candidateId = requireCandidate(session, false);
        validatePage(page, pageSize);
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT s.job_id AS "jobId", s.created_at AS "savedAt", j.title, j.status,
                       j.published_at AS "publishedAt", j.deadline,
                       c.approval_status AS "approvalStatus",
                       EXISTS (
                         SELECT 1 FROM company_membership m JOIN user_account owner ON owner.id = m.user_id
                         WHERE m.company_id = c.id AND m.role = 'OWNER' AND m.active = TRUE
                           AND owner.status = 'ACTIVE' AND owner.email_verified_at IS NOT NULL
                       ) AS "hasAvailableOwner"
                FROM saved_job s JOIN job_post j ON j.id = s.job_id
                JOIN company c ON c.id = j.company_id
                WHERE s.candidate_id = ?
                ORDER BY s.created_at DESC, s.job_id DESC
                LIMIT ? OFFSET ?
                """, candidateId, pageSize, (page - 1) * pageSize);
        Long total = jdbc.queryForObject("SELECT count(*) FROM saved_job WHERE candidate_id = ?", Long.class, candidateId);
        List<Map<String, Object>> data = new ArrayList<>(rows.size());
        Instant now = Instant.now();
        for (Map<String, Object> row : rows) {
            boolean publishedBefore = row.get("publishedAt") != null;
            boolean stateAllowsRead = !"DRAFT".equals(row.get("status"))
                    && (!"CLOSED".equals(row.get("status")) || publishedBefore);
            boolean available = "APPROVED".equals(row.get("approvalStatus"))
                    && Boolean.TRUE.equals(row.get("hasAvailableOwner")) && stateAllowsRead;
            boolean accepting = available && "PUBLISHED".equals(row.get("status"))
                    && (row.get("deadline") == null || toInstant(row.get("deadline")).isAfter(now));
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("jobId", row.get("jobId"));
            item.put("savedAt", ISO_INSTANT.format(toInstant(row.get("savedAt"))));
            item.put("available", available);
            item.put("acceptingApplications", accepting);
            item.put("title", available ? row.get("title") : null);
            data.add(item);
        }
        Map<String, Object> meta = Map.of("page", page, "pageSize", pageSize, "total", total == null ? 0L : total);
        return Map.of("data", data, "meta", meta);
    }

    @Transactional
    public void saveJob(SessionAuthContext session, UUID jobId) {
        UUID candidateId = requireCandidate(session, true);
        requireUuid4(jobId);
        Map<String, Object> visibility = jobVisibility(jobId);
        if (visibility == null || !Boolean.TRUE.equals(visibility.get("available"))) {
            throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Job not found");
        }
        int inserted = jdbc.update("""
                INSERT INTO saved_job (candidate_id, job_id) VALUES (?, ?)
                ON CONFLICT (candidate_id, job_id) DO NOTHING
                """, candidateId, jobId);
        if (inserted == 1) {
            appendOutbox("candidate", candidateId, "saved_job.created", 0,
                    Map.of("candidateId", candidateId, "jobId", jobId));
        }
    }

    @Transactional
    public void removeSavedJob(SessionAuthContext session, UUID jobId) {
        UUID candidateId = requireCandidate(session, true);
        requireUuid4(jobId);
        int deleted = jdbc.update("DELETE FROM saved_job WHERE candidate_id = ? AND job_id = ?", candidateId, jobId);
        if (deleted == 1) {
            appendOutbox("candidate", candidateId, "saved_job.deleted", 0,
                    Map.of("candidateId", candidateId, "jobId", jobId));
        }
    }

    private UUID requireCandidate(SessionAuthContext session, boolean lock) {
        if (session == null || session.session() == null) {
            throw new IdentityAuthException(401, "UNAUTHORIZED", "Session cookie required");
        }
        UUID candidateId = session.session().userId();
        String sql = """
                SELECT u.status, u.email_verified_at,
                       EXISTS (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'CANDIDATE') AS candidate
                FROM user_account u WHERE u.id = ?
                """ + (lock ? " FOR UPDATE" : "");
        Map<String, Object> user;
        try {
            user = jdbc.queryForMap(sql, candidateId);
        } catch (EmptyResultDataAccessException missing) {
            throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "User not found");
        }
        if (!"ACTIVE".equals(user.get("status"))) throw forbidden("User account is locked");
        if (user.get("email_verified_at") == null) {
            throw new IdentityAuthException(403, "EMAIL_NOT_VERIFIED", "Email verification required");
        }
        if (!Boolean.TRUE.equals(user.get("candidate"))) throw forbidden("User is not a candidate");
        Boolean profileExists = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM candidate_profile WHERE user_id = ?)", Boolean.class, candidateId);
        if (!Boolean.TRUE.equals(profileExists)) throw conflict("STATE_CONFLICT", "Candidate profile is missing");
        return candidateId;
    }

    private Map<String, Object> profile(UUID candidateId) {
        Map<String, Object> result = profileRow(candidateId, false);
        List<UUID> skillIds = jdbc.query("""
                SELECT skill_id FROM candidate_skill WHERE candidate_id = ? ORDER BY skill_id
                """, (rs, row) -> rs.getObject("skill_id", UUID.class), candidateId);
        result.put("skillIds", skillIds);
        return result;
    }

    private Map<String, Object> profileRow(UUID candidateId, boolean lock) {
        try {
            return jdbc.queryForMap("""
                    SELECT u.full_name AS "name", u.email, cp.phone, cp.headline, cp.summary,
                           cp.location, cp.version
                    FROM candidate_profile cp JOIN user_account u ON u.id = cp.user_id
                    WHERE cp.user_id = ?
                    """ + (lock ? " FOR UPDATE OF cp" : ""), candidateId);
        } catch (EmptyResultDataAccessException missing) {
            throw conflict("STATE_CONFLICT", "Candidate profile is missing");
        }
    }

    private void assertActiveSkills(List<UUID> skillIds) {
        if (skillIds.isEmpty()) return;
        String placeholders = String.join(",", java.util.Collections.nCopies(skillIds.size(), "?"));
        List<UUID> active = jdbc.query("SELECT id FROM skill WHERE active = TRUE AND id IN (" + placeholders + ")",
                (rs, row) -> rs.getObject("id", UUID.class), skillIds.toArray());
        if (active.size() != skillIds.size()) throw badRequest("Inactive or unknown skill");
    }

    private void replaceSkills(UUID candidateId, List<UUID> skillIds) {
        jdbc.update("DELETE FROM candidate_skill WHERE candidate_id = ?", candidateId);
        if (skillIds.isEmpty()) return;
        jdbc.batchUpdate("INSERT INTO candidate_skill (candidate_id, skill_id) VALUES (?, ?)", skillIds, skillIds.size(),
                (statement, skillId) -> {
                    statement.setObject(1, candidateId);
                    statement.setObject(2, skillId);
                });
    }

    private Map<String, Object> jobVisibility(UUID jobId) {
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT j.status, j.published_at AS "publishedAt", j.deadline,
                       c.approval_status AS "approvalStatus",
                       EXISTS (
                         SELECT 1 FROM company_membership m JOIN user_account owner ON owner.id = m.user_id
                         WHERE m.company_id = c.id AND m.role = 'OWNER' AND m.active = TRUE
                           AND owner.status = 'ACTIVE' AND owner.email_verified_at IS NOT NULL
                       ) AS "hasAvailableOwner"
                FROM job_post j JOIN company c ON c.id = j.company_id WHERE j.id = ?
                """, jobId);
        if (rows.isEmpty()) return null;
        Map<String, Object> row = rows.getFirst();
        boolean publishedBefore = row.get("publishedAt") != null;
        boolean stateAllowsRead = !"DRAFT".equals(row.get("status"))
                && (!"CLOSED".equals(row.get("status")) || publishedBefore);
        boolean available = "APPROVED".equals(row.get("approvalStatus"))
                && Boolean.TRUE.equals(row.get("hasAvailableOwner")) && stateAllowsRead;
        return Map.of("available", available);
    }

    private void appendOutbox(String aggregateType, UUID aggregateId, String eventType, int aggregateVersion,
            Map<String, Object> payload) {
        jdbc.update("""
                INSERT INTO outbox_event (aggregate_type, aggregate_id, event_type, payload, schema_version, aggregate_version)
                VALUES (?, ?, ?, ?::jsonb, 1, ?)
                """, aggregateType, aggregateId, eventType, json.writeValueAsString(payload), aggregateVersion);
    }

    private List<UUID> normalizeSkills(List<String> values) {
        if (values == null || values.size() > 50) throw badRequest("Invalid skill IDs");
        if (values.stream().anyMatch(value -> value == null
                || !value.matches("(?i)^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$"))) {
            throw badRequest("Invalid skill IDs");
        }
        try {
            return values.stream().map(UUID::fromString).distinct().sorted(Comparator.comparing(UUID::toString)).toList();
        } catch (IllegalArgumentException invalid) {
            throw badRequest("Invalid skill IDs");
        }
    }

    private void requireUuid4(UUID id) {
        if (id == null || id.version() != 4) throw badRequest("Invalid UUID");
    }

    private String requiredText(String value, int max, String message) {
        String normalized = optionalText(value, max);
        if (normalized == null) throw badRequest(message);
        return normalized;
    }

    private String optionalText(String value, int max) {
        if (value == null) return null;
        String normalized = Normalizer.normalize(value.trim(), Normalizer.Form.NFC);
        if (normalized.codePointCount(0, normalized.length()) > max) throw badRequest("Profile field is too long");
        return normalized.isEmpty() ? null : normalized;
    }

    private void validatePage(int page, int pageSize) {
        if (page < 1 || pageSize < 1 || pageSize > 100) throw badRequest("Invalid pagination");
    }

    private Instant toInstant(Object value) {
        if (value instanceof java.sql.Timestamp timestamp) return timestamp.toInstant();
        if (value instanceof java.time.OffsetDateTime offsetDateTime) return offsetDateTime.toInstant();
        if (value instanceof Instant instant) return instant;
        throw new IllegalStateException("Unexpected timestamp value");
    }

    private IdentityAuthException forbidden(String message) {
        return new IdentityAuthException(403, "FORBIDDEN", message);
    }

    private IdentityAuthException badRequest(String message) {
        return new IdentityAuthException(400, "VALIDATION_FAILED", message);
    }

    private IdentityAuthException conflict(String code, String message) {
        return new IdentityAuthException(409, code, message);
    }
}
