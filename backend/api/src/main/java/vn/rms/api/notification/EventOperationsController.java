package vn.rms.api.notification;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/admin/events")
public class EventOperationsController {
    private static final String COLUMNS = "id, aggregate_type, aggregate_id, event_type, status, attempt_count, "
            + "next_retry_at, locked_until, last_error_code, created_at, processed_at, schema_version, aggregate_version";
    private final JdbcTemplate jdbc;

    public EventOperationsController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public record RetryRequest(String reason) {}

    @GetMapping
    @Transactional(readOnly = true)
    public Map<String, Object> list(HttpServletRequest request,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String eventType,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        adminId(request);
        int currentPage = Math.max(1, page);
        int size = Math.min(50, Math.max(1, pageSize));
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> arguments = new ArrayList<>();
        if (status != null && !status.isEmpty()) { where.append(" AND status = ?"); arguments.add(status); }
        if (eventType != null && !eventType.isEmpty()) { where.append(" AND event_type = ?"); arguments.add(eventType); }
        Long total = jdbc.queryForObject("SELECT count(*) FROM outbox_event" + where, Long.class, arguments.toArray());
        List<Object> pageArguments = new ArrayList<>(arguments);
        pageArguments.add(size);
        pageArguments.add((long) (currentPage - 1) * size);
        List<Map<String, Object>> data = jdbc.query("SELECT " + COLUMNS + " FROM outbox_event" + where
                + " ORDER BY created_at DESC LIMIT ? OFFSET ?", this::mapEvent, pageArguments.toArray());
        return Map.of("data", data, "meta", Map.of("page", currentPage, "pageSize", size, "total", total));
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public ApiEnvelope<Map<String, Object>> detail(HttpServletRequest request, @PathVariable UUID id) {
        adminId(request);
        return new ApiEnvelope<>(event(id));
    }

    @PostMapping("/{id}/retry")
    @Transactional
    public ApiEnvelope<Map<String, Boolean>> retry(HttpServletRequest request, @PathVariable UUID id,
            @RequestBody(required = false) RetryRequest body) {
        UUID actorId = adminId(request);
        if (body == null || body.reason() == null || body.reason().trim().isEmpty()) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Reason is required to retry a failed event");
        }
        Map<String, Object> current = event(id);
        if (!"FAILED".equals(current.get("status"))) {
            throw new IdentityAuthException(409, "STATE_CONFLICT", "Only FAILED events can be retried by administrator");
        }
        int updated = jdbc.update("""
                UPDATE outbox_event SET status = 'PENDING', attempt_count = 0, locked_until = NULL,
                    lease_token = NULL, next_retry_at = now(), last_error_code = NULL
                WHERE id = ? AND status = 'FAILED'
                """, id);
        if (updated != 1) throw new IdentityAuthException(409, "STATE_CONFLICT", "Failed to reset event status for retry");
        jdbc.update("""
                INSERT INTO audit_log (id, actor_id, action, entity_type, entity_id, reason, trace_id)
                VALUES (?, ?, 'OUTBOX_EVENT_RETRY', 'OUTBOX_EVENT', ?, ?, ?)
                """, UUID.randomUUID(), actorId, id, body.reason(), UUID.randomUUID());
        return new ApiEnvelope<>(Map.of("success", true));
    }

    private Map<String, Object> event(UUID id) {
        List<Map<String, Object>> records = jdbc.query("SELECT " + COLUMNS + " FROM outbox_event WHERE id = ?",
                this::mapEvent, id);
        if (records.isEmpty()) throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Outbox event not found");
        return records.getFirst();
    }

    private Map<String, Object> mapEvent(ResultSet row, int index) throws SQLException {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", row.getObject("id", UUID.class));
        result.put("aggregateType", row.getString("aggregate_type"));
        result.put("aggregateId", row.getObject("aggregate_id", UUID.class));
        result.put("eventType", row.getString("event_type"));
        result.put("status", row.getString("status"));
        result.put("attemptCount", row.getInt("attempt_count"));
        result.put("nextRetryAt", iso(row.getTimestamp("next_retry_at")));
        result.put("lockedUntil", iso(row.getTimestamp("locked_until")));
        result.put("lastErrorCode", row.getString("last_error_code"));
        result.put("createdAt", iso(row.getTimestamp("created_at")));
        result.put("processedAt", iso(row.getTimestamp("processed_at")));
        result.put("schemaVersion", row.getInt("schema_version"));
        result.put("aggregateVersion", row.getInt("aggregate_version"));
        return result;
    }

    private String iso(Timestamp time) {
        return time == null ? null : time.toInstant().toString();
    }

    private UUID adminId(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context) || context.session() == null) {
            throw new IdentityAuthException(401, "SESSION_INVALID", "Authentication required");
        }
        if (!context.session().roles().contains("ADMIN")) {
            throw new IdentityAuthException(403, "ACTION_FORBIDDEN", "Only administrators can manage outbox events");
        }
        return context.session().userId();
    }
}
