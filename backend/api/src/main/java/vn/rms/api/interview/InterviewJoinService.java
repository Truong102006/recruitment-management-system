package vn.rms.api.interview;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;
import vn.rms.core.interview.InterviewRules;

@Service
public class InterviewJoinService {
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final String environment, domain, appId, secret;

    public InterviewJoinService(JdbcTemplate jdbc, ObjectMapper json,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment,
            @Value("${JITSI_DOMAIN:}") String domain, @Value("${JITSI_APP_ID:}") String appId,
            @Value("${JITSI_APP_SECRET:}") String secret) {
        this.jdbc = jdbc; this.json = json; this.environment = environment;
        this.domain = domain; this.appId = appId; this.secret = secret;
    }

    @Transactional
    public Map<String, Object> join(SessionAuthContext actor, UUID interviewId) {
        UUID userId = actor.session().userId();
        List<Map<String, Object>> scopes = jdbc.queryForList("""
                SELECT a.id AS application_id, a.candidate_id, j.id AS job_id, j.company_id
                FROM interview i JOIN application a ON a.id = i.application_id
                JOIN job_post j ON j.id = a.job_id WHERE i.id = ?
                """, interviewId);
        if (scopes.isEmpty()) throw notFound();
        Map<String, Object> scope = scopes.getFirst();
        jdbc.queryForList("SELECT id FROM user_account WHERE id = ? FOR UPDATE", userId);
        jdbc.queryForList("SELECT id FROM company WHERE id = ? FOR UPDATE", scope.get("company_id"));
        jdbc.queryForList("SELECT id FROM job_post WHERE id = ? FOR UPDATE", scope.get("job_id"));
        jdbc.queryForList("SELECT id FROM application WHERE id = ? FOR UPDATE", scope.get("application_id"));
        List<Map<String, Object>> rows = jdbc.queryForList("SELECT * FROM interview WHERE id = ? FOR UPDATE", interviewId);
        if (rows.isEmpty()) throw notFound();
        Map<String, Object> row = rows.getFirst();
        Boolean eligible = jdbc.queryForObject("""
                SELECT EXISTS (
                  SELECT 1 FROM interview_participant p JOIN user_account u ON u.id = p.user_id
                  JOIN company c ON c.id = ?
                  LEFT JOIN company_membership m ON m.user_id = u.id AND m.company_id = c.id
                  WHERE p.interview_id = ? AND u.id = ? AND u.status = 'ACTIVE' AND u.email_verified_at IS NOT NULL
                    AND c.approval_status = 'APPROVED'
                    AND EXISTS (SELECT 1 FROM company_membership owner JOIN user_account ou ON ou.id = owner.user_id
                      WHERE owner.company_id = c.id AND owner.active AND owner.role = 'OWNER'
                        AND ou.status = 'ACTIVE' AND ou.email_verified_at IS NOT NULL)
                    AND ((p.participant_role = 'CANDIDATE' AND u.id = ? AND EXISTS
                      (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'CANDIDATE'))
                    OR (p.participant_role = 'INTERVIEWER' AND COALESCE(m.active, false) AND EXISTS
                      (SELECT 1 FROM user_role r WHERE r.user_id = u.id AND r.role = 'INTERVIEWER'))))
                """, Boolean.class, scope.get("company_id"), interviewId, userId, scope.get("candidate_id"));
        if (!Boolean.TRUE.equals(eligible)) throw forbidden();
        Instant now = jdbc.queryForObject("SELECT clock_timestamp()", Timestamp.class).toInstant();
        long ttl = InterviewRules.joinTtlSeconds(((Timestamp) row.get("start_at")).toInstant(),
                ((Timestamp) row.get("end_at")).toInstant(), (String) row.get("status"), now);
        if (!"ACTIVE".equals(row.get("room_access_state"))) throw forbidden();
        if ("production".equals(environment) && (domain.isEmpty() || appId.isEmpty() || secret.isEmpty())) {
            throw unavailable();
        }
        String effectiveDomain = domain.isEmpty() ? "meet.jit.si" : domain;
        String effectiveApp = appId.isEmpty() ? "rms-app" : appId;
        String effectiveSecret = secret.isEmpty() ? "local_jitsi_secret_key_32_bytes_long!" : secret;
        String room = "rms-" + interviewId;
        Instant expiry = now.plusSeconds(ttl);
        try {
            Map<String, Object> header = new LinkedHashMap<>();
            header.put("alg", "HS256"); header.put("typ", "JWT"); header.put("kid", effectiveApp);
            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("aud", effectiveApp); payload.put("iss", "recruitment-management-system");
            payload.put("sub", userId.toString()); payload.put("room", room);
            payload.put("generation", row.get("access_generation")); payload.put("exp", expiry.getEpochSecond());
            payload.put("context", Map.of("user", Map.of("id", userId.toString())));
            Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
            String content = encoder.encodeToString(json.writeValueAsBytes(header)) + "."
                    + encoder.encodeToString(json.writeValueAsBytes(payload));
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(effectiveSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            String token = content + "." + encoder.encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
            String expiresAt = new DateTimeFormatterBuilder().appendInstant(3).toFormatter().format(expiry);
            return Map.of("roomConfig", Map.of("domain", effectiveDomain, "roomName", room),
                    "token", token, "ttlSeconds", ttl, "expiresAt", expiresAt);
        } catch (Exception failure) {
            throw unavailable();
        }
    }

    private IdentityAuthException notFound() { return new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Interview or application not found"); }
    private IdentityAuthException forbidden() { return new IdentityAuthException(403, "ACTION_FORBIDDEN", "Interview access denied"); }
    private IdentityAuthException unavailable() { return new IdentityAuthException(503, "VIDEO_UNAVAILABLE", "Video room is unavailable"); }
}
