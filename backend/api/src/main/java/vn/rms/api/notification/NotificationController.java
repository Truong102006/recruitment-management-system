package vn.rms.api.notification;

import jakarta.servlet.http.HttpServletRequest;
import java.sql.Timestamp;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    private final JdbcTemplate jdbc;

    public NotificationController(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Map<String, Object> list(HttpServletRequest request,
            @RequestParam(defaultValue = "1") String page,
            @RequestParam(defaultValue = "20") String pageSize) {
        UUID userId = userId(request);
        int currentPage = pagination(page, 42_949_673);
        int size = pagination(pageSize, 50);
        long offset = (long) (currentPage - 1) * size;
        List<Map<String, Object>> items = jdbc.query("""
                SELECT id, title, content, target_type, target_id, read_at, created_at
                FROM notification WHERE user_id = ? ORDER BY created_at DESC, id DESC LIMIT ? OFFSET ?
                """, (row, index) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", row.getObject("id", UUID.class));
            item.put("title", row.getString("title"));
            item.put("content", row.getString("content"));
            item.put("targetType", row.getString("target_type"));
            item.put("targetId", row.getObject("target_id", UUID.class));
            Timestamp readAt = row.getTimestamp("read_at");
            item.put("readAt", readAt == null ? null : readAt.toInstant().toString());
            item.put("createdAt", row.getTimestamp("created_at").toInstant().toString());
            return item;
        }, userId, size, offset);
        Map<String, Object> counts = jdbc.queryForMap("""
                SELECT count(*) AS total, count(*) FILTER (WHERE read_at IS NULL) AS unread
                FROM notification WHERE user_id = ?
                """, userId);
        return Map.of("data", items, "meta", Map.of("page", currentPage, "pageSize", size,
                "total", counts.get("total"), "unreadCount", counts.get("unread")));
    }

    @PatchMapping("/{id}/read")
    @Transactional
    public ApiEnvelope<Map<String, Boolean>> markRead(HttpServletRequest request, @PathVariable UUID id) {
        UUID userId = userId(request);
        int changed = jdbc.update("UPDATE notification SET read_at = now() WHERE id = ? AND user_id = ? AND read_at IS NULL",
                id, userId);
        if (changed == 0 && !Boolean.TRUE.equals(jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM notification WHERE id = ? AND user_id = ?)",
                Boolean.class, id, userId))) {
            throw new IdentityAuthException(404, "RESOURCE_NOT_FOUND", "Notification not found or access denied");
        }
        return new ApiEnvelope<>(Map.of("success", true));
    }

    private UUID userId(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context) || context.session() == null) {
            throw new IdentityAuthException(401, "SESSION_INVALID", "Must be authenticated to view notifications");
        }
        return context.session().userId();
    }

    private int pagination(String value, int maximum) {
        if (value == null || !value.matches("[0-9]+")) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Invalid notification pagination");
        }
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 1 || parsed > maximum) throw new NumberFormatException();
            return parsed;
        } catch (NumberFormatException invalid) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Invalid notification pagination");
        }
    }
}
