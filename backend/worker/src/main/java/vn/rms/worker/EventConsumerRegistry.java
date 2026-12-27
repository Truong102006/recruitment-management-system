package vn.rms.worker;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class EventConsumerRegistry {
    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final DateTimeFormatter LOCAL_DATE_TIME =
            DateTimeFormatter.ofPattern("HH:mm:ss d/M/yyyy", Locale.forLanguageTag("vi-VN")).withZone(VIETNAM);

    private final JdbcTemplate jdbcTemplate;
    private final CvEventConsumer cvEventConsumer;

    public EventConsumerRegistry(JdbcTemplate jdbcTemplate, CvEventConsumer cvEventConsumer) {
        this.jdbcTemplate = jdbcTemplate;
        this.cvEventConsumer = cvEventConsumer;
    }

    public void consume(OutboxEventRecord event) {
        switch (event.eventType()) {
            case "interview.proposed" -> proposed(event);
            case "interview.confirmed" -> confirmed(event);
            case "interview.cancelled" -> cancelled(event);
            case "interview.room_revoke_requested" -> revokeRoom(event);
            case "application.result_published" -> publishResult(event);
            case "auth.verification_requested" -> createAuthDelivery(event, "AUTH_VERIFY_EMAIL");
            case "auth.password_reset_requested" -> createAuthDelivery(event, "AUTH_RESET_PASSWORD");
            case "cv.scan_requested", "cv.delete_requested" -> cvEventConsumer.consume(event);
            default -> {
                // Events without a worker consumer are acknowledged, matching the Nest registry.
            }
        }
    }

    private void proposed(OutboxEventRecord event) {
        UUID interviewId = uuid(event, "interviewId");
        String startAt = requiredText(event, "startAt");
        String time = formatTime(startAt);
        if (event.payload().hasNonNull("candidateId")) {
            createNotification(uuid(event, "candidateId"), event.id(), "Đề xuất lịch phỏng vấn mới",
                    "Bạn nhận được đề xuất lịch phỏng vấn vào lúc " + time
                            + ". Vui lòng phản hồi chấp nhận hoặc từ chối.",
                    "INTERVIEW", interviewId);
        }
        var interviewers = event.payload().path("interviewerIds");
        if (interviewers.isArray()) {
            for (var interviewer : interviewers) {
                createNotification(UUID.fromString(interviewer.asText()), event.id(), "Lời mời phỏng vấn mới",
                        "Bạn được phân công phỏng vấn vào lúc " + time + ". Vui lòng phản hồi lịch.",
                        "INTERVIEW", interviewId);
            }
        }
    }

    private void confirmed(OutboxEventRecord event) {
        UUID interviewId = uuid(event, "interviewId");
        String time = formatTime(requiredText(event, "startAt"));
        jdbcTemplate.query("SELECT user_id FROM interview_participant WHERE interview_id = ?", (rs, rowNum) -> {
            createNotification(rs.getObject("user_id", UUID.class), event.id(),
                    "Lịch phỏng vấn đã được xác nhận",
                    "Buổi phỏng vấn đã được xác nhận vào lúc " + time + ". Bạn có thể vào phòng trước 10 phút.",
                    "INTERVIEW", interviewId);
            return null;
        }, interviewId);
    }

    private void cancelled(OutboxEventRecord event) {
        UUID interviewId = uuid(event, "interviewId");
        String reason = event.payload().path("reason").asText("");
        if (reason.isBlank()) {
            reason = "Không có lý do cụ thể";
        }
        String finalReason = reason;
        jdbcTemplate.query("SELECT user_id FROM interview_participant WHERE interview_id = ?", (rs, rowNum) -> {
            createNotification(rs.getObject("user_id", UUID.class), event.id(), "Lịch phỏng vấn đã bị hủy",
                    "Lịch phỏng vấn đã bị hủy. Lý do: " + finalReason, "INTERVIEW", interviewId);
            return null;
        }, interviewId);
    }

    private void revokeRoom(OutboxEventRecord event) {
        int generation = event.payload().path("accessGeneration").asInt(-1);
        if (generation < 0) {
            throw new IllegalArgumentException("Invalid access generation");
        }
        jdbcTemplate.update("""
                UPDATE interview
                SET room_access_state = 'REVOKED'
                WHERE id = ? AND access_generation = ?
                """, uuid(event, "interviewId"), generation);
    }

    private void publishResult(OutboxEventRecord event) {
        var application = jdbcTemplate.query("""
                SELECT a.candidate_id, u.email AS candidate_email, a.result_message, a.status
                FROM application a
                LEFT JOIN user_account u ON u.id = a.candidate_id
                WHERE a.id = ?
                """, (rs, rowNum) -> new ApplicationResult(
                rs.getObject("candidate_id", UUID.class), rs.getString("candidate_email"),
                rs.getString("result_message"), rs.getString("status")), uuid(event, "applicationId"));
        if (application.isEmpty()) {
            return;
        }
        ApplicationResult result = application.getFirst();
        UUID applicationId = uuid(event, "applicationId");
        boolean hired = "HIRED".equals(result.status());
        createNotification(result.candidateId(), event.id(),
                hired ? "Chúc mừng! Bạn đã trúng tuyển" : "Kết quả ứng tuyển",
                result.resultMessage() == null || result.resultMessage().isBlank()
                        ? "Kết quả ứng tuyển của bạn đã được công bố." : notificationExcerpt(result.resultMessage()),
                "APPLICATION", applicationId);
        if (result.email() != null && !result.email().isBlank()) {
            insertEmailDelivery(event.id(), result.candidateId(),
                    hired ? "APPLICATION_RESULT_HIRED" : "APPLICATION_RESULT_REJECTED", result.email());
        }
    }

    static String notificationExcerpt(String message) {
        // PostgreSQL varchar(1000) counts Unicode code points, not UTF-16 units.
        return message.codePointCount(0, message.length()) <= 1000
                ? message : message.substring(0, message.offsetByCodePoints(0, 999)) + "…";
    }

    private void createAuthDelivery(OutboxEventRecord event, String template) {
        insertEmailDelivery(event.id(), uuid(event, "userId"), template, requiredText(event, "email"));
    }

    private void insertEmailDelivery(UUID eventId, UUID userId, String template, String email) {
        jdbcTemplate.update("""
                INSERT INTO email_delivery
                    (id, event_id, user_id, template_code, recipient_email, status, attempt_count, next_retry_at)
                VALUES (?, ?, ?, ?, ?, 'PENDING', 0, now())
                ON CONFLICT (event_id, user_id, template_code) DO NOTHING
                """, UUID.randomUUID(), eventId, userId, template, email);
    }

    private void createNotification(UUID userId, UUID eventId, String title, String content,
            String targetType, UUID targetId) {
        jdbcTemplate.update("""
                INSERT INTO notification (id, user_id, event_id, title, content, target_type, target_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (user_id, event_id) DO NOTHING
                """, UUID.randomUUID(), userId, eventId, title, content, targetType, targetId);
    }

    static String formatTime(String value) {
        return LOCAL_DATE_TIME.format(java.time.Instant.parse(value));
    }

    private static UUID uuid(OutboxEventRecord event, String field) {
        return UUID.fromString(requiredText(event, field));
    }

    private static String requiredText(OutboxEventRecord event, String field) {
        String value = event.payload().path(field).asText(null);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing outbox field " + field);
        }
        return value;
    }

    private record ApplicationResult(UUID candidateId, String email, String resultMessage, String status) {
    }
}
