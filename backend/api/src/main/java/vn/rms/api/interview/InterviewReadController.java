package vn.rms.api.interview;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import tools.jackson.databind.JsonNode;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.http.HttpStatus;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api")
public class InterviewReadController {
    private static final Set<String> STATUSES = Set.of("PROPOSED", "CONFIRMED", "DECLINED", "EXPIRED",
            "CANCELLED", "COMPLETED", "NO_SHOW");
    private final JdbcTemplate jdbc;
    private final InterviewProposalService proposals;
    private final InterviewJoinService joins;

    private final InterviewLifecycleService lifecycle;
    private final InterviewEvaluationService evaluations;

    public InterviewReadController(JdbcTemplate jdbc, InterviewProposalService proposals, InterviewJoinService joins,
            InterviewLifecycleService lifecycle, InterviewEvaluationService evaluations) {
        this.jdbc = jdbc;
        this.proposals = proposals;
        this.joins = joins;
        this.lifecycle = lifecycle;
        this.evaluations = evaluations;
    }

    @PostMapping("/interviews/{id}/join")
    public org.springframework.http.ResponseEntity<ApiEnvelope<Map<String, Object>>> join(
            HttpServletRequest request, @PathVariable UUID id) {
        return org.springframework.http.ResponseEntity.ok().header("Cache-Control", "no-store")
                .body(new ApiEnvelope<>(joins.join(actor(request), id)));
    }

    @PostMapping("/applications/{id}/interviews")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiEnvelope<Map<String, Object>> propose(HttpServletRequest request, @PathVariable UUID id,
            @RequestHeader(value = "Idempotency-Key", required = false) String key,
            @RequestBody InterviewScheduleRequest body) {
        return new ApiEnvelope<>(proposals.propose(actor(request), id, body, key));
    }

    @PostMapping("/interviews/{id}/respond")
    public ApiEnvelope<Map<String, Object>> respond(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "interviewVersion", "response");
        String response = choice(body, "response", "ACCEPTED", "DECLINED");
        return new ApiEnvelope<>(lifecycle.respond(actor(request).session().userId(), id,
                number(body, "interviewVersion", 0, Integer.MAX_VALUE - 1), response));
    }

    @PostMapping("/interviews/{id}/reschedule")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiEnvelope<Map<String, Object>> reschedule(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody RescheduleInterviewRequest body) {
        return new ApiEnvelope<>(proposals.reschedule(actor(request), id, body));
    }

    @PostMapping("/interviews/{id}/cancel")
    public ApiEnvelope<Map<String, Object>> cancel(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "interviewVersion", "reason");
        return new ApiEnvelope<>(lifecycle.cancel(actor(request).session().userId(), id,
                number(body, "interviewVersion", 0, Integer.MAX_VALUE - 1), requiredText(body, "reason", 1000)));
    }

    @GetMapping("/applications/{id}/evaluations")
    public ApiEnvelope<List<Map<String, Object>>> scorecards(HttpServletRequest request, @PathVariable UUID id) {
        return new ApiEnvelope<>(evaluations.scorecards(actor(request).session().userId(), id));
    }

    @PostMapping("/applications/{id}/mark-interviewed")
    public ApiEnvelope<Map<String, Object>> markInterviewed(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "version");
        return new ApiEnvelope<>(evaluations.markInterviewed(actor(request).session().userId(), id,
                number(body, "version", 0, Integer.MAX_VALUE - 1)));
    }

    @GetMapping("/interviews/{id}/evaluation-context")
    public ApiEnvelope<Map<String, Object>> evaluationContext(HttpServletRequest request, @PathVariable UUID id) {
        return new ApiEnvelope<>(evaluations.context(actor(request).session().userId(), id));
    }

    @PatchMapping("/interviews/{id}/attendance")
    public ApiEnvelope<Map<String, Object>> attendance(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "participantId", "attendance", "reason", "version");
        UUID participant;
        try {
            participant = UUID.fromString(requiredText(body, "participantId", 36));
        } catch (IllegalArgumentException invalid) {
            throw badRequest("Invalid participantId");
        }
        String status = choice(body, "attendance", "UNKNOWN", "ATTENDED", "ABSENT");
        if (body.has("reason") && !body.path("reason").isTextual()) throw badRequest("Invalid reason");
        return new ApiEnvelope<>(evaluations.attendance(actor(request).session().userId(), id, participant,
                status, "ABSENT".equals(status) ? requiredText(body, "reason", 1000) : null,
                number(body, "version", 0, Integer.MAX_VALUE - 1)));
    }

    @GetMapping("/interviews/{id}/evaluation")
    public ApiEnvelope<Map<String, Object>> scorecard(HttpServletRequest request, @PathVariable UUID id) {
        return new ApiEnvelope<>(evaluations.ownScorecard(actor(request).session().userId(), id));
    }

    @PutMapping("/interviews/{id}/evaluation")
    public ApiEnvelope<Map<String, Object>> scorecard(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "technicalScore", "communicationScore", "fitScore", "recommendation", "note", "version");
        var input = new InterviewEvaluationService.Scorecard(
                number(body, "technicalScore", 1, 5), number(body, "communicationScore", 1, 5),
                number(body, "fitScore", 1, 5), choice(body, "recommendation", "HIRE", "HOLD", "REJECT"),
                requiredText(body, "note", 5000),
                body.has("version") ? number(body, "version", 0, Integer.MAX_VALUE - 1) : null);
        return new ApiEnvelope<>(evaluations.save(actor(request).session().userId(), id, input));
    }

    @PostMapping("/interviews/{id}/complete")
    public ApiEnvelope<Map<String, Object>> complete(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "version");
        return new ApiEnvelope<>(evaluations.finish(actor(request).session().userId(), id,
                number(body, "version", 0, Integer.MAX_VALUE - 1), "COMPLETED", null));
    }

    @PostMapping("/interviews/{id}/no-show")
    public ApiEnvelope<Map<String, Object>> noShow(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody JsonNode body) {
        fields(body, "version", "reason");
        return new ApiEnvelope<>(evaluations.finish(actor(request).session().userId(), id,
                number(body, "version", 0, Integer.MAX_VALUE - 1), "NO_SHOW", requiredText(body, "reason", 1000)));
    }

    private void fields(JsonNode body, String... allowed) {
        if (body == null || !body.isObject()) throw badRequest("Expected a JSON object");
        Set<String> fields = Set.of(allowed);
        for (var entry : body.properties()) {
            if (!fields.contains(entry.getKey())) throw badRequest("Unexpected field: " + entry.getKey());
        }
    }

    private int number(JsonNode body, String name, int min, int max) {
        var value = body.path(name);
        if (!value.isIntegralNumber() || !value.canConvertToInt()
                || value.intValue() < min || value.intValue() > max) throw badRequest("Invalid " + name);
        return value.intValue();
    }

    private String choice(JsonNode body, String name, String... values) {
        var node = body.path(name);
        if (!node.isTextual() || !Set.of(values).contains(node.asText())) throw badRequest("Invalid " + name);
        return node.asText();
    }

    private String requiredText(JsonNode body, String name, int max) {
        var node = body.path(name);
        if (!node.isTextual()) throw badRequest("Invalid " + name);
        String value = java.text.Normalizer.normalize(node.asText().strip(), java.text.Normalizer.Form.NFC);
        if (value.isEmpty() || value.codePointCount(0, value.length()) > max) throw badRequest("Invalid " + name);
        return value;
    }

    @GetMapping("/interviews")
    @Transactional(readOnly = true)
    public ApiEnvelope<List<Map<String, Object>>> list(HttpServletRequest request,
            @RequestParam(required = false) UUID companyId, @RequestParam(required = false) String status,
            @RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        SessionAuthContext actor = actor(request);
        if (status != null && !STATUSES.contains(status)) throw badRequest("Invalid interview status");
        Instant start = parseTime(from);
        Instant end = parseTime(to);
        if (start != null && end != null && !start.isBefore(end)) throw badRequest("from must be before to");
        return new ApiEnvelope<>(visible(actor, companyId, null, status, start, end));
    }

    @GetMapping("/applications/{id}/interviews")
    @Transactional(readOnly = true)
    public ApiEnvelope<List<Map<String, Object>>> listForApplication(HttpServletRequest request, @PathVariable UUID id) {
        SessionAuthContext actor = actor(request);
        List<Map<String, Object>> scope = jdbc.queryForList("""
                SELECT a.candidate_id AS "candidateId", j.company_id AS "companyId"
                FROM application a JOIN job_post j ON j.id = a.job_id WHERE a.id = ?
                """, id);
        if (scope.isEmpty()) throw notFound();
        UUID userId = actor.session().userId();
        UUID companyId = (UUID) scope.getFirst().get("companyId");
        boolean recruiter = hasRecruiterAccess(userId, companyId);
        List<Map<String, Object>> result = visible(actor, null, id, null, null, null);
        if (!userId.equals(scope.getFirst().get("candidateId")) && !recruiter
                && (!actor.session().roles().contains("INTERVIEWER") || result.isEmpty())) throw notFound();
        return new ApiEnvelope<>(result);
    }

    @GetMapping("/interviews/{id}")
    @Transactional(readOnly = true)
    public ApiEnvelope<Map<String, Object>> detail(HttpServletRequest request, @PathVariable UUID id) {
        SessionAuthContext actor = actor(request);
        List<Map<String, Object>> visible = visible(actor, null, null, null, null, null, id);
        if (visible.isEmpty()) throw notFound();
        List<Map<String, Object>> access = jdbc.queryForList("""
                SELECT c.approval_status = 'APPROVED' AND EXISTS (
                    SELECT 1 FROM company_membership owner JOIN user_account ou ON ou.id = owner.user_id
                    WHERE owner.company_id = c.id AND owner.active AND owner.role = 'OWNER'
                      AND ou.status = 'ACTIVE' AND ou.email_verified_at IS NOT NULL) AS operational,
                  COALESCE(m.active AND m.role IN ('OWNER','RECRUITER'), false)
                    AND EXISTS (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'RECRUITER') AS recruiter,
                  EXISTS (SELECT 1 FROM interview_participant p WHERE p.interview_id = i.id AND p.user_id = u.id
                    AND ((p.participant_role = 'CANDIDATE' AND EXISTS
                      (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'CANDIDATE'))
                    OR (p.participant_role = 'INTERVIEWER' AND COALESCE(m.active, false) AND EXISTS
                      (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'INTERVIEWER')))) AS participant
                FROM interview i JOIN application a ON a.id = i.application_id JOIN job_post j ON j.id = a.job_id
                JOIN company c ON c.id = j.company_id JOIN user_account u ON u.id = ?
                LEFT JOIN company_membership m ON m.user_id = u.id AND m.company_id = c.id
                WHERE i.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                """, actor.session().userId(), id);
        if (access.isEmpty()) throw notFound();
        boolean recruiter = Boolean.TRUE.equals(access.getFirst().get("recruiter"));
        if (!recruiter && !Boolean.TRUE.equals(access.getFirst().get("participant"))) throw notFound();
        return new ApiEnvelope<>(view(id, actor.session().userId(), recruiter,
                Boolean.TRUE.equals(access.getFirst().get("operational"))));
    }

    private List<Map<String, Object>> visible(SessionAuthContext actor, UUID companyId, UUID applicationId,
            String status, Instant start, Instant end) {
        return visible(actor, companyId, applicationId, status, start, end, null);
    }

    private List<Map<String, Object>> visible(SessionAuthContext actor, UUID companyId, UUID applicationId,
            String status, Instant start, Instant end, UUID interviewId) {
        UUID userId = actor.session().userId();
        StringBuilder filters = new StringBuilder();
        List<Object> args = new ArrayList<>();
        args.add(userId); args.add(userId); args.add(userId); args.add(userId); args.add(userId);
        addFilter(filters, args, "c.id", companyId);
        addFilter(filters, args, "a.id", applicationId);
        addFilter(filters, args, "i.id", interviewId);
        addFilter(filters, args, "i.status", status);
        if (start != null) { filters.append(" AND i.start_at >= ?"); args.add(Timestamp.from(start)); }
        if (end != null) { filters.append(" AND i.start_at < ?"); args.add(Timestamp.from(end)); }
        List<Map<String, Object>> rows = jdbc.queryForList("""
                SELECT i.id, COALESCE(m.role IN ('OWNER','RECRUITER') AND rr.user_id IS NOT NULL, false) AS recruiter,
                  ((p.participant_role = 'CANDIDATE' AND cr.user_id IS NOT NULL)
                    OR (p.participant_role = 'INTERVIEWER' AND m.user_id IS NOT NULL AND ir.user_id IS NOT NULL)) IS TRUE AS participant,
                  (c.approval_status = 'APPROVED') AS operational
                FROM interview i JOIN application a ON a.id = i.application_id
                JOIN job_post j ON j.id = a.job_id JOIN company c ON c.id = j.company_id
                LEFT JOIN interview_participant p ON p.interview_id = i.id AND p.user_id = ?
                LEFT JOIN company_membership m ON m.company_id = c.id AND m.user_id = ? AND m.active
                LEFT JOIN user_role rr ON rr.user_id = ? AND rr.role = 'RECRUITER'
                LEFT JOIN user_role cr ON cr.user_id = ? AND cr.role = 'CANDIDATE'
                LEFT JOIN user_role ir ON ir.user_id = ? AND ir.role = 'INTERVIEWER'
                WHERE ((m.role IN ('OWNER','RECRUITER') AND rr.user_id IS NOT NULL)
                  OR (p.participant_role = 'CANDIDATE' AND cr.user_id IS NOT NULL)
                  OR (p.participant_role = 'INTERVIEWER' AND m.user_id IS NOT NULL AND ir.user_id IS NOT NULL))
                """ + filters + " ORDER BY i.start_at, i.id", args.toArray());
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            boolean recruiter = Boolean.TRUE.equals(row.get("recruiter"))
                    && actor.session().roles().contains("RECRUITER");
            if (recruiter || Boolean.TRUE.equals(row.get("participant"))) {
                result.add(view((UUID) row.get("id"), userId, recruiter, Boolean.TRUE.equals(row.get("operational"))));
            }
        }
        return result;
    }

    Map<String, Object> view(UUID id, UUID userId, boolean recruiter, boolean operational) {
        Map<String, Object> result = jdbc.queryForObject("""
                SELECT i.id, j.title AS "jobTitle", i.application_id AS "applicationId", i.start_at AS "startAt",
                    i.end_at AS "endAt", i.status, i.room_access_state AS "roomAccessState",
                    i.replaces_interview_id AS "replacesInterviewId", i.expires_at AS "expiresAt",
                    i.version, i.created_at AS "createdAt", i.cancel_reason AS "cancelReason",
                    i.outcome_reason AS "outcomeReason", i.completed_at AS "completedAt", i.cancelled_at AS "cancelledAt"
                FROM interview i JOIN application a ON a.id = i.application_id
                JOIN job_post j ON j.id = a.job_id WHERE i.id = ?
                """, (row, index) -> mapInterview(row, recruiter), id);
        List<Map<String, Object>> participants = jdbc.query("""
                SELECT p.user_id, p.participant_role, p.response, p.responded_at, p.attendance,
                    p.attendance_reason, p.version, u.full_name, u.email
                FROM interview_participant p JOIN user_account u ON u.id = p.user_id
                WHERE p.interview_id = ? ORDER BY p.participant_role, u.full_name
                """, (row, index) -> mapParticipant(row, userId, recruiter), id);
        Map<String, Object> own = participants.stream().filter(item -> userId.equals(item.get("userId")))
                .findFirst().orElse(null);
        result.put("participants", participants);
        result.put("canManage", recruiter && operational);
        result.put("canRespond", own != null && "PENDING".equals(own.get("response")) && operational);
        result.put("canJoin", own != null && operational && "ACTIVE".equals(result.get("roomAccessState")));
        return result;
    }

    private Map<String, Object> mapInterview(ResultSet row, boolean recruiter) throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>();
        for (String field : List.of("id", "jobTitle", "applicationId", "status", "roomAccessState", "replacesInterviewId",
                "version", "cancelReason")) result.put(field, row.getObject(field));
        for (String field : List.of("startAt", "endAt", "expiresAt", "createdAt", "completedAt", "cancelledAt")) {
            Timestamp value = row.getTimestamp(field);
            result.put(field, value == null ? null : value.toInstant().toString());
        }
        result.put("outcomeReason", recruiter ? row.getString("outcomeReason") : null);
        return result;
    }

    private Map<String, Object> mapParticipant(ResultSet row, UUID userId, boolean recruiter) throws SQLException {
        UUID participantId = row.getObject("user_id", UUID.class);
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("userId", participantId);
        item.put("participantRole", row.getString("participant_role"));
        item.put("response", row.getString("response"));
        Timestamp responded = row.getTimestamp("responded_at");
        item.put("respondedAt", responded == null ? null : responded.toInstant().toString());
        item.put("attendance", row.getString("attendance"));
        item.put("version", row.getInt("version"));
        item.put("fullName", row.getString("full_name"));
        if (recruiter || participantId.equals(userId)) {
            item.put("email", row.getString("email"));
            item.put("attendanceReason", row.getString("attendance_reason"));
        }
        return item;
    }

    private boolean hasRecruiterAccess(UUID userId, UUID companyId) {
        return Boolean.TRUE.equals(jdbc.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM user_account u JOIN user_role r ON r.user_id = u.id
                  JOIN company_membership m ON m.user_id = u.id
                  WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                    AND r.role = 'RECRUITER' AND m.company_id = ? AND m.active = TRUE
                    AND m.role IN ('OWNER','RECRUITER'))
                """, Boolean.class, userId, companyId));
    }

    private void addFilter(StringBuilder sql, List<Object> args, String column, Object value) {
        if (value != null) { sql.append(" AND ").append(column).append(" = ?"); args.add(value); }
    }

    private Instant parseTime(String value) {
        if (value == null) return null;
        try { return Instant.parse(value); }
        catch (DateTimeParseException invalid) { throw badRequest("Invalid interview timestamp"); }
    }

    private SessionAuthContext actor(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (value instanceof SessionAuthContext context && context.session() != null) return context;
        throw new IdentityAuthException(401, "SESSION_INVALID", "Authentication required");
    }

    private IdentityAuthException notFound() {
        return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Interview or application not found");
    }

    private IdentityAuthException badRequest(String message) {
        return new IdentityAuthException(400, "VALIDATION_FAILED", message);
    }
}
