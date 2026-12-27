package vn.rms.api.interview;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationRepository;
import static vn.rms.api.interview.InterviewLifecycleService.*;

@Service
public class InterviewEvaluationService {
    record Scorecard(int technical, int communication, int fit, String recommendation, String note, Integer version) {}
    record Attendance(UUID userId, String participantRole, String attendance,
            String attendanceReason, boolean hasScorecard, int version) {}

    private final JdbcTemplate jdbc;
    private final ApplicationRepository applications;
    private final InterviewLifecycleService lifecycle;

    public InterviewEvaluationService(JdbcTemplate jdbc, ApplicationRepository applications,
            InterviewLifecycleService lifecycle) {
        this.jdbc = jdbc;
        this.applications = applications;
        this.lifecycle = lifecycle;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> scorecards(UUID actor, UUID applicationId) {
        var app = applications.scope(applicationId, false).orElseThrow(InterviewLifecycleService::notFound);
        lifecycle.requireRecruiter(actor, app);
        return jdbc.queryForList("""
                SELECT e.id, e.interview_id AS "interviewId", e.interviewer_id AS "interviewerId",
                    e.technical_score AS "technicalScore", e.communication_score AS "communicationScore",
                    e.fit_score AS "fitScore", e.recommendation, e.internal_note AS note, e.version
                FROM evaluation e JOIN interview i ON i.id = e.interview_id
                WHERE i.application_id = ? ORDER BY e.submitted_at, e.id
                """, applicationId);
    }

    @Transactional
    public Map<String, Object> markInterviewed(UUID actor, UUID applicationId, int version) {
        var initial = applications.scope(applicationId, false).orElseThrow(InterviewLifecycleService::notFound);
        applications.lockUsers(List.of(actor, initial.candidateId()));
        applications.lockCompany(initial.companyId());
        var app = applications.scope(applicationId, true).orElseThrow(InterviewLifecycleService::notFound);
        lifecycle.requireRecruiter(actor, app);
        requireVersion(version, app.version());
        if (!"INTERVIEW_SCHEDULED".equals(app.status()) || !applications.readyForHire(applicationId)) {
            throw state("Finish all interviews and required scorecards first");
        }
        lifecycle.transition(app, actor, "INTERVIEWED", "STATUS_CHANGE");
        return Map.of("applicationId", applicationId, "status", "INTERVIEWED", "version", version + 1);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> context(UUID actor, UUID id) {
        var interview = lifecycle.interview(id);
        var app = scope(interview);
        lifecycle.requireRecruiter(actor, app);
        return Map.of("id", id, "applicationId", app.id(), "version", interview.version(),
                "status", interview.status(), "endAt", interview.end().toString(),
                "serverTime", lifecycle.now().toString(), "participants", attendanceRows(id));
    }

    @Transactional
    public Map<String, Object> attendance(UUID actor, UUID id, UUID user, String value, String reason, int version) {
        var app = lifecycle.lock(lifecycle.interview(id), actor);
        lifecycle.requireRecruiter(actor, app);
        assertOpen(lifecycle.interview(id), app, lifecycle.now());
        var attendance = attendance(id, user);
        requireVersion(version, attendance.version());
        if (attendance.hasScorecard() && !"ATTENDED".equals(value)) {
            throw state("Attendance cannot be removed after a scorecard has been submitted");
        }
        jdbc.update("""
                UPDATE interview_participant SET attendance = ?, attendance_reason = ?, attendance_recorded_by = ?,
                    attendance_recorded_at = clock_timestamp(), version = version + 1
                WHERE interview_id = ? AND user_id = ?
                """, value, reason, actor, id, user);
        lifecycle.audit(actor, id, "INTERVIEW_ATTENDANCE_RECORDED", value);
        return Map.of("userId", user, "attendance", value, "version", version + 1);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> ownScorecard(UUID actor, UUID id) {
        var interview = lifecycle.interview(id);
        var app = scope(interview);
        var attendance = requireInterviewer(actor, id, app);
        var result = new LinkedHashMap<String, Object>();
        result.put("scorecard", card(id, actor));
        result.put("editable", isOpen(interview, app, lifecycle.now()) && "ATTENDED".equals(attendance.attendance()));
        return result;
    }

    @Transactional
    public Map<String, Object> save(UUID actor, UUID id, Scorecard input) {
        var app = lifecycle.lock(lifecycle.interview(id), actor);
        var attendance = requireInterviewer(actor, id, app);
        assertOpen(lifecycle.interview(id), app, lifecycle.now());
        if (!"ATTENDED".equals(attendance.attendance())) throw state("The interviewer must have attended");
        var old = card(id, actor);
        UUID scorecardId;
        int version;
        if (old == null) {
            if (input.version() != null) throw state("A new scorecard must not have a version");
            scorecardId = UUID.randomUUID();
            version = 0;
            jdbc.update("""
                    INSERT INTO evaluation (id, interview_id, interviewer_id, technical_score, communication_score,
                        fit_score, recommendation, internal_note) VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                    """, scorecardId, id, actor, input.technical(), input.communication(), input.fit(),
                    input.recommendation(), input.note());
        } else {
            if (input.version() == null) throw state("A version is required to update the scorecard");
            requireVersion(input.version(), (int) old.get("version"));
            scorecardId = (UUID) old.get("id");
            version = input.version() + 1;
            jdbc.update("""
                    UPDATE evaluation SET technical_score = ?, communication_score = ?, fit_score = ?,
                        recommendation = ?, internal_note = ?, version = ?, updated_at = clock_timestamp()
                    WHERE id = ?
                    """, input.technical(), input.communication(), input.fit(), input.recommendation(),
                    input.note(), version, scorecardId);
        }
        applications.appendEvent("EVALUATION", scorecardId, "evaluation.submitted", version,
                Map.of("evaluationId", scorecardId, "interviewId", id, "interviewerId", actor));
        return card(id, actor);
    }

    @Transactional
    public Map<String, Object> finish(UUID actor, UUID id, int version, String outcome, String reason) {
        var app = lifecycle.lock(lifecycle.interview(id), actor);
        lifecycle.requireRecruiter(actor, app);
        var interview = lifecycle.interview(id);
        Instant now = lifecycle.now();
        assertOpen(interview, app, now);
        requireVersion(version, interview.version());
        var rows = attendanceRows(id);
        var candidate = rows.stream().filter(p -> "CANDIDATE".equals(p.participantRole())).findFirst()
                .orElseThrow(() -> state("Candidate is missing"));
        var panel = rows.stream().filter(p -> "INTERVIEWER".equals(p.participantRole())).toList();
        boolean completed = "COMPLETED".equals(outcome);
        if (completed) {
            var attended = panel.stream().filter(p -> "ATTENDED".equals(p.attendance())).toList();
            if (!"ATTENDED".equals(candidate.attendance()) || rows.stream().anyMatch(p -> "UNKNOWN".equals(p.attendance()))
                    || attended.isEmpty() || attended.stream().anyMatch(p -> !p.hasScorecard())) {
                throw state("Candidate attendance, attendance for all participants and attended scorecards are required");
            }
        } else if (now.isBefore(interview.end().plusSeconds(1800)) || (!"ABSENT".equals(candidate.attendance())
                && (panel.isEmpty() || panel.stream().anyMatch(p -> !"ABSENT".equals(p.attendance()))))) {
            throw state("No-show requires a 30-minute wait and the candidate or all interviewers to be absent");
        }
        jdbc.update("""
                UPDATE interview SET status = ?, outcome_reason = ?, completed_at = clock_timestamp(),
                    version = version + 1, access_generation = access_generation + 1,
                    room_access_state = 'REVOKE_PENDING', updated_at = clock_timestamp() WHERE id = ?
                """, outcome, reason, id);
        lifecycle.release(id, outcome);
        lifecycle.revoke(interview, outcome);
        lifecycle.event(interview, completed ? "interview.completed" : "interview.no_show",
                completed ? Map.of("interviewId", id, "applicationId", app.id())
                        : Map.of("interviewId", id, "applicationId", app.id(), "reason", outcome));
        lifecycle.audit(actor, id, "INTERVIEW_" + outcome, reason == null ? outcome : reason);

        String status = app.status();
        if ("INTERVIEW_SCHEDULED".equals(status) && applications.readyForHire(app.id())) {
            lifecycle.transition(app, actor, "INTERVIEWED", "STATUS_CHANGE");
            status = "INTERVIEWED";
        }
        return Map.of("id", id, "status", outcome, "version", version + 1, "applicationStatus", status);
    }

    private ApplicationScope scope(Interview interview) {
        return applications.scope(interview.applicationId(), false).orElseThrow(InterviewLifecycleService::notFound);
    }

    private Attendance requireInterviewer(UUID actor, UUID id, ApplicationScope app) {
        var participant = lifecycle.participants(id).stream()
                .filter(p -> p.id().equals(actor) && "INTERVIEWER".equals(p.role())).findFirst()
                .orElseThrow(() -> forbidden("Only assigned interviewers may access their scorecard"));
        lifecycle.requireParticipant(app, participant);
        return attendance(id, actor);
    }

    private Attendance attendance(UUID id, UUID actor) {
        return attendanceRows(id).stream().filter(p -> p.userId().equals(actor)).findFirst()
                .orElseThrow(InterviewLifecycleService::notFound);
    }

    private List<Attendance> attendanceRows(UUID id) {
        return jdbc.query("""
                SELECT p.user_id, p.participant_role, p.attendance, p.attendance_reason, p.version, e.id IS NOT NULL
                FROM interview_participant p LEFT JOIN evaluation e
                  ON e.interview_id = p.interview_id AND e.interviewer_id = p.user_id
                WHERE p.interview_id = ? ORDER BY p.participant_role, p.user_id
                """, (rs, row) -> new Attendance(rs.getObject(1, UUID.class), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getBoolean(6), rs.getInt(5)), id);
    }

    private Map<String, Object> card(UUID id, UUID actor) {
        var rows = jdbc.queryForList("""
                SELECT id, interview_id AS "interviewId", interviewer_id AS "interviewerId",
                    technical_score AS "technicalScore", communication_score AS "communicationScore",
                    fit_score AS "fitScore", recommendation, internal_note AS note, version
                FROM evaluation WHERE interview_id = ? AND interviewer_id = ?
                """, id, actor);
        return rows.isEmpty() ? null : rows.getFirst();
    }

    private boolean isOpen(Interview interview, ApplicationScope app, Instant now) {
        return "CONFIRMED".equals(interview.status()) && !List.of("HIRED", "REJECTED", "WITHDRAWN").contains(app.status())
                && !now.isBefore(interview.end());
    }

    private void assertOpen(Interview interview, ApplicationScope app, Instant now) {
        if (!isOpen(interview, app, now)) throw state("Interview is not open for evaluation");
    }
}
