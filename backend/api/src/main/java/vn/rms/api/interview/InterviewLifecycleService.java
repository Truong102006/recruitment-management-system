package vn.rms.api.interview;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationRepository;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.interview.InterviewRules;

@Service
public class InterviewLifecycleService {
    record Interview(UUID id, UUID applicationId, UUID organizer, UUID replaces, String status,
            Instant start, Instant end, Instant expiry, int version, int generation) {}
    record Participant(UUID id, String role, String response) {}

    private final JdbcTemplate jdbc;
    private final ApplicationRepository applications;

    public InterviewLifecycleService(JdbcTemplate jdbc, ApplicationRepository applications,
            org.springframework.beans.factory.ObjectProvider<InterviewReadController> reader) {
        this.jdbc = jdbc;
        this.applications = applications;
        this.readerProvider = reader;
    }

    private final org.springframework.beans.factory.ObjectProvider<InterviewReadController> readerProvider;

    @Transactional
    public Map<String, Object> respond(UUID actor, UUID id, int version, String response) {
        Interview initial = interview(id);
        ApplicationScope app = lock(initial, actor);
        Interview interview = interview(id);
        var people = participants(id);
        var participant = people.stream().filter(p -> p.id().equals(actor)).findFirst()
                .orElseThrow(() -> forbidden("Only assigned participants may respond"));
        requireParticipant(app, participant);
        requireVersion(version, interview.version());
        Instant now = now();
        if (!"PROPOSED".equals(interview.status()) || !now.isBefore(interview.expiry())) {
            throw state("The proposal is no longer open");
        }
        if (!"PENDING".equals(participant.response())) throw state("The invitation already has a response");

        boolean accepted = "ACCEPTED".equals(response);
        boolean allAccepted = accepted && people.stream()
                .allMatch(p -> p.id().equals(actor) || "ACCEPTED".equals(p.response()));
        jdbc.update("""
                UPDATE interview_participant SET response = ?, responded_at = clock_timestamp(), version = version + 1
                WHERE interview_id = ? AND user_id = ?
                """, response, id, actor);
        event(interview, "interview.responded", Map.of("interviewId", id, "userId", actor, "response", response));
        if (allAccepted) confirm(app, interview, people, actor, now);
        else {
            jdbc.update("""
                    UPDATE interview SET status = ?, version = version + 1, updated_at = clock_timestamp()
                    WHERE id = ?
                    """, accepted ? "PROPOSED" : "DECLINED", id);
        }
        audit(actor, id, "interview.responded", response);
        if (!accepted) {
            jdbc.update("""
                    INSERT INTO notification (id, user_id, event_id, title, content, target_type, target_id)
                    SELECT ?, ?, id, 'Đề xuất phỏng vấn bị từ chối',
                        'Một người tham gia đã từ chối đề xuất lịch phỏng vấn.', 'INTERVIEW', ?
                    FROM outbox_event WHERE aggregate_id = ? AND aggregate_version = ?
                        AND event_type = 'interview.responded'
                    ON CONFLICT (user_id, event_id) DO NOTHING
                    """, UUID.randomUUID(), interview.organizer(), id, id, interview.version() + 1);
        }
        return readerProvider.getObject().view(id, actor, false, true);
    }

    @Transactional
    public Map<String, Object> cancel(UUID actor, UUID id, int version, String reason) {
        var app = lock(interview(id), actor);
        requireRecruiter(actor, app);
        var interview = interview(id);
        requireVersion(version, interview.version());
        if (!List.of("PROPOSED", "CONFIRMED").contains(interview.status()) || !interview.start().isAfter(now())) {
            throw state("Only an open interview that has not started can be cancelled");
        }
        for (UUID replacement : jdbc.query("""
                SELECT id FROM interview WHERE replaces_interview_id = ? AND status = 'PROPOSED' FOR UPDATE
                """, (rs, row) -> rs.getObject(1, UUID.class), id)) {
            cancelRow(interview(replacement), actor, "ORIGINAL_CANCELLED");
        }
        cancelRow(interview, actor, reason);
        if ("CONFIRMED".equals(interview.status()) && "INTERVIEW_SCHEDULED".equals(app.status())) {
            boolean hasRound = count("""
                    SELECT count(*) FROM interview WHERE application_id = ?
                    AND status IN ('CONFIRMED', 'COMPLETED', 'NO_SHOW')
                    """, app.id()) > 0;
            transition(app, actor, hasRound ? "INTERVIEW_SCHEDULED" : "SHORTLISTED", "INTERVIEW_CANCELLED");
        }
        return readerProvider.getObject().view(id, actor, true, true);
    }

    private void confirm(ApplicationScope app, Interview interview, List<Participant> people, UUID actor, Instant now) {
        requireRecruiter(interview.organizer(), app);
        if (!List.of("SHORTLISTED", "INTERVIEW_SCHEDULED").contains(app.status())) {
            throw state("Application cannot be scheduled");
        }
        var interviewers = people.stream().filter(p -> "INTERVIEWER".equals(p.role())).map(Participant::id).toList();
        InterviewRules.validateSchedule(interview.start(), interview.end(), app.candidateId(), interviewers, now);
        people.forEach(p -> requireParticipant(app, p));
        if (interview.replaces() != null) {
            var old = interview(interview.replaces());
            if (!"CONFIRMED".equals(old.status()) || !old.start().isAfter(now)
                    || !app.id().equals(old.applicationId())) throw state("The original interview can no longer be replaced");
            cancelRow(old, actor, "RESCHEDULED");
        }
        try {
            for (Participant p : people) {
                jdbc.update("""
                        INSERT INTO interview_reservation (interview_id, user_id, start_at, end_at)
                        VALUES (?, ?, ?, ?)
                        """, interview.id(), p.id(), Timestamp.from(interview.start()), Timestamp.from(interview.end()));
            }
        } catch (DataIntegrityViolationException conflict) {
            if (conflict.getMostSpecificCause() instanceof java.sql.SQLException sql && "23P01".equals(sql.getSQLState())) {
                throw new IdentityAuthException(409, "TIME_CONFLICT", "A participant already has an overlapping interview");
            }
            throw conflict;
        }
        jdbc.update("UPDATE interview SET status = 'CONFIRMED', version = version + 1, updated_at = clock_timestamp() WHERE id = ?",
                interview.id());
        transition(app, interview.organizer(), "INTERVIEW_SCHEDULED", "INTERVIEW_CONFIRMED");
        event(interview, "interview.confirmed", Map.of("interviewId", interview.id(),
                "applicationId", app.id(), "startAt", interview.start().toString(), "endAt", interview.end().toString()));
        if (interview.replaces() != null) {
            event(interview, "interview.rescheduled", Map.of("interviewId", interview.id(),
                    "oldInterviewId", interview.replaces(), "applicationId", app.id()));
        }
        audit(actor, interview.id(), "interview.confirmed", "ALL_ACCEPTED");
    }

    private void cancelRow(Interview interview, UUID actor, String reason) {
        boolean confirmed = "CONFIRMED".equals(interview.status());
        jdbc.update("""
                UPDATE interview SET status = 'CANCELLED', cancel_reason = ?, cancelled_at = clock_timestamp(),
                    cancelled_by = ?, room_access_state = ?, access_generation = access_generation + 1,
                    version = version + 1, updated_at = clock_timestamp() WHERE id = ?
                """, reason, actor, confirmed ? "REVOKE_PENDING" : "REVOKED", interview.id());
        release(interview.id(), reason);
        event(interview, "interview.cancelled", Map.of("interviewId", interview.id(), "applicationId", interview.applicationId(),
                "reason", reason, "cancelledBy", actor));
        if (confirmed) revoke(interview, reason);
        audit(actor, interview.id(), "interview.cancelled", reason);
    }

    ApplicationScope lock(Interview interview, UUID actor) {
        var scope = applications.scope(interview.applicationId(), false).orElseThrow(InterviewLifecycleService::notFound);
        List<UUID> users = new ArrayList<>(List.of(actor, interview.organizer(), scope.candidateId()));
        participants(interview.id()).forEach(p -> users.add(p.id()));
        if (interview.replaces() != null) participants(interview.replaces()).forEach(p -> users.add(p.id()));
        for (UUID user : users.stream().distinct().sorted(Comparator.comparing(UUID::toString)).toList()) {
            jdbc.queryForList("SELECT id FROM user_account WHERE id = ? FOR UPDATE", user);
        }
        jdbc.queryForList("SELECT id FROM company WHERE id = ? FOR UPDATE", scope.companyId());
        jdbc.queryForList("SELECT id FROM job_post WHERE id = ? FOR UPDATE", scope.jobId());
        var locked = applications.scope(scope.id(), true).orElseThrow(InterviewLifecycleService::notFound);
        jdbc.queryForList("SELECT id FROM interview WHERE id IN (?, ?) ORDER BY id FOR UPDATE",
                interview.id(), interview.replaces() == null ? interview.id() : interview.replaces());
        return locked;
    }

    Interview interview(UUID id) {
        return jdbc.query("""
                SELECT id, application_id, created_by, replaces_interview_id, status, start_at, end_at,
                    expires_at, version, access_generation FROM interview WHERE id = ?
                """, (rs, row) -> new Interview(id, rs.getObject("application_id", UUID.class),
                rs.getObject("created_by", UUID.class), rs.getObject("replaces_interview_id", UUID.class),
                rs.getString("status"), rs.getTimestamp("start_at").toInstant(),
                rs.getTimestamp("end_at").toInstant(), rs.getTimestamp("expires_at").toInstant(),
                rs.getInt("version"), rs.getInt("access_generation")), id).stream().findFirst()
                .orElseThrow(InterviewLifecycleService::notFound);
    }

    List<Participant> participants(UUID id) {
        return jdbc.query("SELECT user_id, participant_role, response FROM interview_participant WHERE interview_id = ?",
                (rs, row) -> new Participant(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3)), id);
    }

    void requireRecruiter(UUID actor, ApplicationScope app) {
        applications.requireRecruiter(actor, app.companyId(), false);
        if (count("SELECT count(*) FROM user_role WHERE user_id = ? AND role = 'RECRUITER'", actor) == 0) {
            throw forbidden("Recruiter role required");
        }
    }

    void requireParticipant(ApplicationScope app, Participant participant) {
        if (!"APPROVED".equals(applications.requireCompanyApproved(app.companyId()))
                || count("""
                SELECT count(*) FROM user_account u JOIN user_role r ON r.user_id = u.id
                WHERE u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL AND r.role = ?
                """, participant.id(), participant.role()) == 0) throw forbidden("Participant is no longer eligible");
        if ("INTERVIEWER".equals(participant.role()) && count("""
                SELECT count(*) FROM company_membership WHERE user_id = ? AND company_id = ? AND active
                """, participant.id(), app.companyId()) == 0) throw forbidden("Active interviewer membership required");
    }

    void transition(ApplicationScope app, UUID actor, String to, String historyType) {
        applications.changeStatus(app.id(), app.version(), app.status(), to);
        applications.appendHistory(app.id(), app.candidateId(), actor, "USER", historyType, app.status(), to,
                null, null, null, null, app.version() + 1);
        applications.appendEvent("APPLICATION", app.id(), "application.status_changed", app.version() + 1,
                Map.of("applicationId", app.id()));
    }

    void release(UUID id, String reason) {
        jdbc.update("""
                UPDATE interview_reservation SET released_at = clock_timestamp(), release_reason = left(?, 100)
                WHERE interview_id = ? AND released_at IS NULL
                """, reason, id);
    }

    void revoke(Interview interview, String reason) {
        event(interview, "interview.room_revoke_requested",
                Map.of("interviewId", interview.id(), "accessGeneration", interview.generation() + 1, "reason", reason));
    }

    void audit(UUID actor, UUID id, String action, String reason) {
        jdbc.update("""
                INSERT INTO audit_log (id, actor_id, action, entity_type, entity_id, reason, trace_id)
                VALUES (?, ?, ?, 'INTERVIEW', ?, ?, ?)
                """, UUID.randomUUID(), actor, action, id, reason, UUID.randomUUID());
    }

    void event(Interview interview, String type, Map<String, Object> payload) {
        applications.appendEvent("INTERVIEW", interview.id(), type, interview.version() + 1, payload);
    }

    int count(String sql, Object... args) {
        return jdbc.queryForObject(sql, Integer.class, args);
    }

    Instant now() {
        return jdbc.queryForObject("SELECT clock_timestamp()", Timestamp.class).toInstant();
    }

    static void requireVersion(int supplied, int current) {
        if (supplied != current) throw new IdentityAuthException(409, "VERSION_CONFLICT", "Version does not match");
    }
    static IdentityAuthException notFound() { return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Resource not found"); }
    static IdentityAuthException state(String message) { return new IdentityAuthException(409, "STATE_CONFLICT", message); }
    static IdentityAuthException forbidden(String message) { return new IdentityAuthException(403, "FORBIDDEN", message); }
}
