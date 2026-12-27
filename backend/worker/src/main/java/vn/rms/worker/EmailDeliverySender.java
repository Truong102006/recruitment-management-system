package vn.rms.worker;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class EmailDeliverySender {
    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;
    private final AuthTokenEnvelopeDecryptor tokenDecryptor;
    private final JavaMailSender mailSender;
    private final String from;
    private final String smtpHost;
    private final String webOrigin;

    public EmailDeliverySender(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper,
            AuthTokenEnvelopeDecryptor tokenDecryptor, JavaMailSender mailSender,
            @Value("${rms.mail.from:noreply@example.test}") String from,
            @Value("${spring.mail.host:127.0.0.1}") String smtpHost,
            @Value("${rms.web-origin:${WEB_ORIGIN:http://127.0.0.1:5173}}") String webOrigin) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
        this.tokenDecryptor = tokenDecryptor;
        this.mailSender = mailSender;
        this.from = from;
        this.smtpHost = smtpHost;
        this.webOrigin = webOrigin == null || webOrigin.isBlank()
                ? "http://127.0.0.1:5173"
                : webOrigin.replaceAll("/+$", "");
    }

    public String send(EmailDeliveryRecord delivery) {
        try {
            MailContent content = buildContent(delivery);
            String messageId = "<" + delivery.id() + "@" + safeMessageIdHost() + ">";
            MimeMessage prototype = mailSender.createMimeMessage();
            var message = new StableMessage(prototype.getSession(), messageId);
            MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
            helper.setFrom(from);
            helper.setTo(delivery.recipientEmail());
            helper.setSubject(content.subject());
            helper.setText(content.body(), false);
            message.setHeader("Message-ID", messageId);
            mailSender.send(message);
            return messageId;
        } catch (Exception exception) {
            throw new IllegalStateException("Email delivery failed", exception);
        }
    }

    private MailContent buildContent(EmailDeliveryRecord delivery) throws Exception {
        if ("APPLICATION_RESULT_HIRED".equals(delivery.templateCode())
                || "APPLICATION_RESULT_REJECTED".equals(delivery.templateCode())) {
            String decision = delivery.templateCode().substring("APPLICATION_RESULT_".length());
            String message = jdbcTemplate.queryForObject("""
                    SELECT a.result_message FROM outbox_event e
                    JOIN application a ON a.id = e.aggregate_id
                    JOIN user_account u ON u.id = a.candidate_id
                    WHERE e.id = ? AND e.event_type = 'application.result_published'
                      AND a.candidate_id = ? AND a.status = ? AND u.email = ?
                      AND a.result_published_at IS NOT NULL
                    """, String.class, delivery.eventId(), delivery.userId(), decision, delivery.recipientEmail());
            if (message == null || message.isBlank()) {
                throw new IllegalStateException("Public result unavailable");
            }
            return new MailContent("Kết quả ứng tuyển", "Kết quả: " + decision + "\nThông điệp: " + message);
        }

        if ("AUTH_VERIFY_EMAIL".equals(delivery.templateCode())
                || "AUTH_RESET_PASSWORD".equals(delivery.templateCode())) {
            JsonNode event = loadEventPayload(delivery.eventId());
            String eventType = event.path("eventType").asText();
            String expectedType = "AUTH_VERIFY_EMAIL".equals(delivery.templateCode())
                    ? "auth.verification_requested" : "auth.password_reset_requested";
            String purpose = "AUTH_VERIFY_EMAIL".equals(delivery.templateCode()) ? "VERIFY_EMAIL" : "RESET_PASSWORD";
            JsonNode payload = event.path("payload");
            String tokenId = required(payload, "tokenId");
            String userId = required(payload, "userId");
            String eventEmail = required(payload, "email");
            if (!expectedType.equals(eventType) || !delivery.userId().toString().equals(userId)
                    || !delivery.recipientEmail().equals(eventEmail)) {
                throw new IllegalArgumentException("Auth email event does not match delivery");
            }
            JsonNode envelopeNode = payload.path("encryptedEnvelope");
            String envelope = envelopeNode.isTextual() ? envelopeNode.asText() : objectMapper.writeValueAsString(envelopeNode);
            String token = tokenDecryptor.decrypt(envelope, delivery.eventId().toString(), tokenId, userId, purpose);
            String subject = "AUTH_VERIFY_EMAIL".equals(delivery.templateCode())
                    ? "Xác minh tài khoản của bạn" : "Đặt lại mật khẩu của bạn";
            String path = "AUTH_VERIFY_EMAIL".equals(delivery.templateCode())
                    ? "/verify-email" : "/reset-password";
            String encodedToken = java.net.URLEncoder.encode(token, java.nio.charset.StandardCharsets.UTF_8);
            String link = webOrigin + path + "?token=" + encodedToken;
            return new MailContent(subject,
                    "Mã xác thực của bạn là: " + token + "\nLiên kết thực hiện: " + link);
        }

        Map<String, String> variables = new LinkedHashMap<>();
        variables.put("deliveryId", delivery.id().toString());
        variables.put("userId", delivery.userId().toString());
        String body = variables.entrySet().stream().map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(java.util.stream.Collectors.joining("\n"));
        return new MailContent("Thông báo từ hệ thống tuyển dụng", body);
    }

    private JsonNode loadEventPayload(UUID eventId) throws Exception {
        String json = jdbcTemplate.queryForObject("SELECT jsonb_build_object('eventType', event_type, 'payload', payload)::text "
                + "FROM outbox_event WHERE id = ?", String.class, eventId);
        if (json == null) {
            throw new IllegalStateException("Email event payload is unavailable");
        }
        return objectMapper.readTree(json);
    }

    private static String required(JsonNode node, String field) {
        String value = node.path(field).asText(null);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Auth event is missing " + field);
        }
        return value;
    }

    private String safeMessageIdHost() {
        return smtpHost.replaceAll("[^A-Za-z0-9.-]", "_");
    }

    private record MailContent(String subject, String body) {
    }

    private static final class StableMessage extends jakarta.mail.internet.MimeMessage {
        private final String stableMessageId;

        private StableMessage(jakarta.mail.Session session, String stableMessageId) {
            super(session);
            this.stableMessageId = stableMessageId;
        }

        @Override
        protected void updateMessageID() throws MessagingException {
            setHeader("Message-ID", stableMessageId);
        }
    }
}
