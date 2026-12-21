package vn.rms.api.audit;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/admin/audit")
public class AuditQueryController {
    private final JdbcTemplate jdbc;

    public AuditQueryController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Map<String, Object> list(HttpServletRequest request,
            @RequestParam(required = false) UUID actorId,
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) UUID entityId,
            @RequestParam(required = false) UUID traceId,
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context) || context.session() == null) {
            throw new IdentityAuthException(401, "SESSION_INVALID", "Authentication required");
        }
        if (!context.session().roles().contains("ADMIN")) {
            throw new IdentityAuthException(403, "ACTION_FORBIDDEN", "Only system administrators can access audit logs");
        }
        int currentPage = Math.max(1, page);
        int size = Math.min(50, Math.max(1, pageSize));
        StringBuilder where = new StringBuilder(" WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        addFilter(where, parameters, "actor_id", "=", actorId);
        addFilter(where, parameters, "entity_type", "=", entityType == null || entityType.isEmpty() ? null : entityType);
        addFilter(where, parameters, "entity_id", "=", entityId);
        addFilter(where, parameters, "trace_id", "=", traceId);
        addFilter(where, parameters, "created_at", ">=", parseInstant(from));
        addFilter(where, parameters, "created_at", "<", parseInstant(to));
        Long total = jdbc.queryForObject("SELECT count(*) FROM audit_log" + where, Long.class, parameters.toArray());
        List<Object> paged = new ArrayList<>(parameters);
        paged.add(size);
        paged.add((long) (currentPage - 1) * size);
        List<Map<String, Object>> data = jdbc.query("SELECT id, actor_id, action, entity_type, entity_id, reason, "
                + "trace_id, created_at FROM audit_log" + where + " ORDER BY created_at DESC LIMIT ? OFFSET ?",
                (row, index) -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("id", row.getObject("id", UUID.class));
                    entry.put("actorId", row.getObject("actor_id", UUID.class));
                    entry.put("action", row.getString("action"));
                    entry.put("entityType", row.getString("entity_type"));
                    entry.put("entityId", row.getObject("entity_id", UUID.class));
                    entry.put("reason", row.getString("reason"));
                    entry.put("traceId", row.getObject("trace_id", UUID.class));
                    entry.put("createdAt", row.getTimestamp("created_at").toInstant().toString());
                    return entry;
                }, paged.toArray());
        return Map.of("data", data, "meta", Map.of("page", currentPage, "pageSize", size, "total", total));
    }

    private void addFilter(StringBuilder where, List<Object> parameters, String column, String operator, Object value) {
        if (value == null) return;
        where.append(" AND ").append(column).append(' ').append(operator).append(" ?");
        parameters.add(value);
    }

    private Timestamp parseInstant(String input) {
        if (input == null || input.isEmpty()) return null;
        try {
            return Timestamp.from(Instant.parse(input));
        } catch (DateTimeParseException invalid) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Invalid audit date");
        }
    }
}
