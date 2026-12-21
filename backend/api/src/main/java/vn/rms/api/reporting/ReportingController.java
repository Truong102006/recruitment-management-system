package vn.rms.api.reporting;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/statistics")
public class ReportingController {
    private static final List<String> STAGES = List.of("SCREENING", "SHORTLISTED", "INTERVIEW_SCHEDULED",
            "INTERVIEWED", "HIRED", "REJECTED", "WITHDRAWN");
    private final JdbcTemplate jdbc;

    public ReportingController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public ApiEnvelope<Map<String, Object>> cohort(HttpServletRequest request,
            @RequestParam String from, @RequestParam String to,
            @RequestParam(required = false) UUID companyId, @RequestParam(required = false) UUID jobId) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context) || context.session() == null) {
            throw new IdentityAuthException(401, "SESSION_INVALID", "Authentication required");
        }
        boolean admin = context.session().roles().contains("ADMIN");
        if (!admin && !context.session().roles().contains("RECRUITER")) {
            throw new IdentityAuthException(403, "ACTION_FORBIDDEN", "Statistics require recruiter or admin access");
        }
        Instant start = parseTime(from);
        Instant end = parseTime(to);
        if (!start.isBefore(end) || Duration.between(start, end).compareTo(Duration.ofDays(366)) > 0) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Use from < to and a range of at most 366 days");
        }
        if (!admin && companyId == null) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "A company is required for recruiter statistics");
        }
        if (companyId != null) {
            Boolean allowed = admin
                    ? jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM company WHERE id = ?)", Boolean.class, companyId)
                    : jdbc.queryForObject("""
                            SELECT EXISTS (SELECT 1 FROM company c JOIN company_membership m ON m.company_id = c.id
                              JOIN user_account u ON u.id = m.user_id WHERE c.id = ? AND m.user_id = ?
                              AND m.active = TRUE AND m.role IN ('OWNER', 'RECRUITER') AND u.status = 'ACTIVE')
                            """, Boolean.class, companyId, context.session().userId());
            if (!Boolean.TRUE.equals(allowed)) throw scopeNotFound();
        }
        if (jobId != null) {
            Boolean exists = companyId == null
                    ? jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM job_post WHERE id = ?)", Boolean.class, jobId)
                    : jdbc.queryForObject("SELECT EXISTS (SELECT 1 FROM job_post WHERE id = ? AND company_id = ?)",
                            Boolean.class, jobId, companyId);
            if (!Boolean.TRUE.equals(exists)) throw scopeNotFound();
        }
        StringBuilder filter = new StringBuilder();
        List<Object> args = new ArrayList<>();
        if (companyId != null) { filter.append(" AND j.company_id = ?"); args.add(companyId); }
        if (jobId != null) { filter.append(" AND j.id = ?"); args.add(jobId); }
        List<Object> params = new ArrayList<>();
        params.add(Timestamp.from(start));
        params.add(Timestamp.from(end));
        params.addAll(args);
        Map<String, Object> counts = jdbc.queryForMap("""
                WITH bounds AS (SELECT ?::timestamptz AS start_at, ?::timestamptz AS end_at,
                    statement_timestamp() AS as_of), jobs AS (
                    SELECT j.id, j.published_at FROM job_post j WHERE true
                """ + filter + """
                ), cohort AS (
                    SELECT a.id FROM application a JOIN jobs j ON j.id = a.job_id CROSS JOIN bounds b
                    WHERE a.submitted_at >= b.start_at AND a.submitted_at < b.end_at
                )
                SELECT b.as_of AS "asOf", (SELECT count(*) FROM jobs j
                    WHERE j.published_at >= b.start_at AND j.published_at < b.end_at) AS "publishedJobs",
                    (SELECT count(*) FROM cohort) AS denominator,
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'SCREENING') AS "SCREENING",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'SHORTLISTED') AS "SHORTLISTED",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'INTERVIEW_SCHEDULED') AS "INTERVIEW_SCHEDULED",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'INTERVIEWED') AS "INTERVIEWED",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'HIRED') AS "HIRED",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'REJECTED') AS "REJECTED",
                    (SELECT count(DISTINCT h.application_id) FROM application_history h JOIN cohort c ON c.id = h.application_id
                      WHERE h.created_at <= b.as_of AND h.to_status = 'WITHDRAWN') AS "WITHDRAWN"
                FROM bounds b
                """, params.toArray());
        long denominator = ((Number) counts.get("denominator")).longValue();
        List<Map<String, Object>> stages = new ArrayList<>();
        for (String status : STAGES) {
            long count = ((Number) counts.get(status)).longValue();
            Map<String, Object> stage = new java.util.LinkedHashMap<>();
            stage.put("status", status);
            stage.put("count", count);
            stage.put("rate", denominator == 0 ? null : 100.0 * count / denominator);
            stages.add(stage);
        }
        Map<String, Object> result = new java.util.LinkedHashMap<>();
        result.put("from", from);
        result.put("to", to);
        result.put("companyId", companyId);
        result.put("jobId", jobId);
        result.put("asOf", ((Timestamp) counts.get("asOf")).toInstant().toString());
        result.put("publishedJobs", counts.get("publishedJobs"));
        result.put("denominator", denominator);
        result.put("stages", stages);
        return new ApiEnvelope<>(result);
    }

    private Instant parseTime(String value) {
        try {
            if (!value.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(?:\\.\\d{1,6})?(?:Z|[+-]\\d{2}:\\d{2})")) {
                throw new DateTimeParseException("Invalid timestamp", value, 0);
            }
            return Instant.parse(value);
        } catch (DateTimeParseException invalid) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Invalid reporting timestamp");
        }
    }

    private IdentityAuthException scopeNotFound() {
        return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Reporting scope not found");
    }
}
