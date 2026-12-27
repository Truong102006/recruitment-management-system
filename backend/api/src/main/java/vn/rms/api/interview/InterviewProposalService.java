package vn.rms.api.interview;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.application.ApplicationException;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationModels.IdempotencyClaim;
import vn.rms.core.application.ApplicationRepository;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;
import vn.rms.core.interview.InterviewRules;

@Service
public class InterviewProposalService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final java.time.format.DateTimeFormatter JS_INSTANT = new DateTimeFormatterBuilder().appendInstant(3).toFormatter();
    private final JdbcTemplate jdbc;
    private final ApplicationRepository applications;
    private final org.springframework.beans.factory.ObjectProvider<InterviewReadController> reader;
    private final ObjectMapper json;

    public InterviewProposalService(JdbcTemplate jdbc, ApplicationRepository applications,
            org.springframework.beans.factory.ObjectProvider<InterviewReadController> reader, ObjectMapper json) {
        this.jdbc = jdbc;
        this.applications = applications;
        this.reader = reader;
        this.json = json;
    }

    @Transactional
    public Map<String, Object> propose(SessionAuthContext actor, UUID applicationId,
            InterviewScheduleRequest request, String key) {
        return create(actor, applicationId, request, key, null);
    }

    @Transactional
    public Map<String, Object> reschedule(SessionAuthContext actor, UUID interviewId,
            RescheduleInterviewRequest request) {
        UUID applicationId = jdbc.query("SELECT application_id FROM interview WHERE id = ?",
                (rs, row) -> rs.getObject(1, UUID.class), interviewId).stream().findFirst()
                .orElseThrow(this::notFound);
        return create(actor, applicationId, request, null, interviewId);
    }

    private Map<String, Object> create(SessionAuthContext actor, UUID applicationId,
            InterviewScheduleRequest request, String key, UUID replaces) {
        if (actor == null || actor.session() == null) throw new IdentityAuthException(401, "SESSION_INVALID", "Authentication required");
        if (replaces == null && (key == null || key.isEmpty() || key.length() > 100 || !key.equals(key.trim()))) {
            throw validation("Idempotency-Key must contain 1–100 characters");
        }
        if (request == null || !request.unknownFields().isEmpty() || request.getInterviewerIds() == null) {
            throw validation("Invalid schedule request");
        }
        Instant start = parseTime(request.getStartAt());
        Instant end = parseTime(request.getEndAt());
        List<UUID> interviewers = new ArrayList<>();
        try {
            for (String value : request.getInterviewerIds()) {
                if (value == null || !value.matches("(?i)^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
                    throw new IllegalArgumentException("Invalid UUID");
                }
                interviewers.add(UUID.fromString(value));
            }
        } catch (RuntimeException invalid) {
            throw validation("Invalid interviewer ID");
        }
        interviewers.sort(java.util.Comparator.comparing(UUID::toString));
        UUID actorId = actor.session().userId();
        ApplicationScope initial = applications.scope(applicationId, false).orElseThrow(this::notFound);
        List<UUID> locks = new ArrayList<>(interviewers);
        locks.add(actorId);
        locks.add(initial.candidateId());
        for (UUID id : locks.stream().distinct().sorted(java.util.Comparator.comparing(UUID::toString)).toList()) {
            jdbc.queryForList("SELECT id FROM user_account WHERE id = ? FOR UPDATE", id);
        }
        jdbc.queryForList("SELECT id FROM company WHERE id = ? FOR UPDATE", initial.companyId());
        jdbc.queryForList("SELECT id FROM job_post WHERE id = ? FOR UPDATE", initial.jobId());
        ApplicationScope locked = applications.scope(applicationId, true).orElseThrow(this::notFound);
        if (!initial.companyId().equals(locked.companyId()) || !initial.candidateId().equals(locked.candidateId())) {
            throw notFound();
        }
        try {
            applications.requireRecruiter(actorId, locked.companyId(), false);
        } catch (ApplicationException failure) {
            throw new IdentityAuthException(failure.status(), failure.code(), failure.getMessage());
        }
        if (!"SHORTLISTED".equals(locked.status()) && !"INTERVIEW_SCHEDULED".equals(locked.status())) {
            throw conflict("STATE_CONFLICT", "Application cannot be scheduled");
        }
        String operation = "interview.propose";
        String hash = replaces == null ? requestHash(applicationId, start, end, interviewers) : null;
        if (replaces == null) {
            IdempotencyClaim claim = applications.claimIdempotency(actorId, operation, key, hash);
            if ("conflict".equals(claim.kind())) throw conflict("KEY_CONFLICT", "KEY_CONFLICT");
            if ("in_progress".equals(claim.kind())) throw conflict("REQUEST_IN_PROGRESS", "REQUEST_IN_PROGRESS");
            if ("replay".equals(claim.kind())) return reader.getObject().view(claim.resourceId(), actorId, true, true);
        }
        Timestamp timestamp = jdbc.queryForObject("SELECT clock_timestamp()", Timestamp.class);
        if (timestamp == null) throw new IllegalStateException("Database clock unavailable");
        Instant now = timestamp.toInstant();
        if (replaces != null) {
            verifyReplacement(replaces, ((RescheduleInterviewRequest) request).getInterviewVersion(), applicationId, now);
        }
        InterviewRules.validateSchedule(start, end, locked.candidateId(), interviewers, now);
        Boolean candidateAvailable = jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                    WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL AND r.role = 'CANDIDATE')
                """, Boolean.class, locked.candidateId());
        if (!Boolean.TRUE.equals(candidateAvailable)) throw conflict("STATE_CONFLICT", "The candidate is no longer available for scheduling");
        for (UUID interviewer : interviewers) {
            Boolean eligible = jdbc.queryForObject("""
                    SELECT EXISTS (SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                      JOIN company_membership m ON m.user_id = u.id WHERE u.id = ? AND u.status = 'ACTIVE'
                        AND u.email_verified_at IS NOT NULL AND r.role = 'INTERVIEWER'
                        AND m.company_id = ? AND m.active = TRUE)
                    """, Boolean.class, interviewer, locked.companyId());
            if (!Boolean.TRUE.equals(eligible)) throw validation("Every interviewer must be active and assigned to the company");
        }
        UUID interviewId = UUID.randomUUID();
        byte[] room = new byte[16];
        RANDOM.nextBytes(room);
        jdbc.update("""
                INSERT INTO interview (id, application_id, created_by, start_at, end_at, status, room_key,
                    expires_at, replaces_interview_id, access_generation, room_access_state, version, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, 'PROPOSED', ?, ?, ?, 0, 'ACTIVE', 0, now(), now())
                """, interviewId, applicationId, actorId, Timestamp.from(start), Timestamp.from(end),
                "rk_" + HexFormat.of().formatHex(room), Timestamp.from(start), replaces);
        jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role) VALUES (?, ?, 'CANDIDATE')",
                interviewId, locked.candidateId());
        for (UUID interviewer : interviewers) {
            jdbc.update("INSERT INTO interview_participant (interview_id, user_id, participant_role) VALUES (?, ?, 'INTERVIEWER')",
                    interviewId, interviewer);
        }
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("interviewId", interviewId.toString());
        payload.put("applicationId", applicationId.toString());
        payload.put("candidateId", locked.candidateId().toString());
        payload.put("interviewerIds", interviewers.stream().map(UUID::toString).toList());
        payload.put("startAt", JS_INSTANT.format(start));
        payload.put("endAt", JS_INSTANT.format(end));
        applications.appendEvent("INTERVIEW", interviewId, "interview.proposed", 0, payload);
        jdbc.update("""
                INSERT INTO audit_log (id, actor_id, action, entity_type, entity_id, reason, trace_id)
                VALUES (?, ?, 'interview.proposed', 'INTERVIEW', ?, 'PROPOSED', ?)
                """, UUID.randomUUID(), actorId, interviewId, UUID.randomUUID());
        if (replaces == null) applications.completeIdempotency(actorId, operation, key, hash, interviewId, 201);
        return reader.getObject().view(interviewId, actorId, true, true);
    }

    private void verifyReplacement(UUID oldId, Integer version, UUID applicationId, Instant now) {
        if (version == null || version < 0 || version == Integer.MAX_VALUE) {
            throw validation("Invalid interviewVersion");
        }
        Map<String, Object> old = jdbc.queryForList(
                "SELECT status, version, start_at FROM interview WHERE id = ? AND application_id = ? FOR UPDATE",
                oldId, applicationId).stream().findFirst().orElseThrow(this::notFound);
        if (!version.equals(old.get("version"))) throw conflict("VERSION_CONFLICT", "Interview changed");
        if (!"CONFIRMED".equals(old.get("status")) || !((Timestamp) old.get("start_at")).toInstant().isAfter(now)) {
            throw conflict("STATE_CONFLICT", "Only a confirmed upcoming interview can be rescheduled");
        }
        var pending = jdbc.queryForList("""
                SELECT id, version, expires_at FROM interview WHERE replaces_interview_id = ?
                AND status = 'PROPOSED' FOR UPDATE
                """, oldId);
        for (var proposal : pending) {
            if (((Timestamp) proposal.get("expires_at")).toInstant().isAfter(now)) {
                throw conflict("STATE_CONFLICT", "An active replacement proposal already exists");
            }
            UUID id = (UUID) proposal.get("id");
            jdbc.update("UPDATE interview SET status = 'EXPIRED', version = version + 1, updated_at = clock_timestamp() WHERE id = ?", id);
            applications.appendEvent("INTERVIEW", id, "interview.expired", (int) proposal.get("version") + 1,
                    Map.of("interviewId", id, "applicationId", applicationId));
        }
    }

    private String requestHash(UUID applicationId, Instant start, Instant end, List<UUID> interviewers) {
        try {
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("endAt", JS_INSTANT.format(end));
            payload.put("interviewerIds", interviewers.stream().map(UUID::toString).toList());
            payload.put("startAt", JS_INSTANT.format(start));
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("operation", "interview.propose");
            root.put("payload", payload);
            root.put("target", applicationId.toString());
            byte[] bytes = json.writeValueAsString(root).getBytes(StandardCharsets.UTF_8);
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (java.security.NoSuchAlgorithmException failure) {
            throw new IllegalStateException("SHA-256 unavailable", failure);
        }
    }

    private Instant parseTime(String input) {
        if (input == null || !input.matches(".*T\\d{2}:\\d{2}.*(?:Z|[+-]\\d{2}:\\d{2})$")) {
            throw validation("Invalid interview timestamp");
        }
        try { return Instant.parse(input).truncatedTo(java.time.temporal.ChronoUnit.MILLIS); }
        catch (DateTimeParseException invalid) { throw validation("Invalid interview timestamp"); }
    }
    private IdentityAuthException validation(String message) { return new IdentityAuthException(400, "VALIDATION_FAILED", message); }
    private IdentityAuthException conflict(String code, String message) { return new IdentityAuthException(409, code, message); }
    private IdentityAuthException notFound() { return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Interview or application not found"); }
}
