package vn.rms.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.javamail.JavaMailSender;
import tools.jackson.databind.ObjectMapper;

class EmailDeliverySenderTest {
    private static final String KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final HexFormat HEX = HexFormat.of();

    @Test
    void resultEmailContainsOnlyDecisionAndFullPublicMessage() throws Exception {
        for (String decision : new String[] {"HIRED", "REJECTED"}) {
            UUID event = UUID.randomUUID();
            UUID user = UUID.randomUUID();
            String address = "candidate@example.test";
            String message = "Đ".repeat(3000);
            JdbcTemplate jdbc = mock(JdbcTemplate.class);
            when(jdbc.queryForObject(anyString(), eq(String.class), eq(event), eq(user), eq(decision), eq(address)))
                    .thenReturn(message);
            JavaMailSender mail = mock(JavaMailSender.class);
            when(mail.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
            var sender = new EmailDeliverySender(jdbc, new ObjectMapper(), mock(AuthTokenEnvelopeDecryptor.class),
                    mail, "noreply@example.test", "localhost", "https://web.example.test");
            sender.send(new EmailDeliveryRecord(UUID.randomUUID(), event, user,
                    "APPLICATION_RESULT_" + decision, address, 1));
            var sent = forClass(MimeMessage.class);
            verify(mail).send(sent.capture());
            assertEquals("Kết quả: " + decision + "\nThông điệp: " + message, sent.getValue().getContent());
        }
    }

    @Test
    void authDeliveryUsesDecryptedTokenAndDeterministicMessageId() throws Exception {
        UUID eventId = UUID.randomUUID();
        UUID deliveryId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID tokenId = UUID.randomUUID();
        String email = "candidate@example.test";
        ObjectMapper objectMapper = new ObjectMapper();
        String envelope = encrypt("safe-test-token", eventId.toString(), tokenId.toString(), userId.toString(),
                "VERIFY_EMAIL", objectMapper);
        String eventPayload = objectMapper.writeValueAsString(Map.of(
                "eventType", "auth.verification_requested",
                "payload", Map.of("userId", userId.toString(), "email", email,
                        "tokenId", tokenId.toString(), "encryptedEnvelope", envelope)));

        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject(anyString(), eq(String.class), eq(eventId))).thenReturn(eventPayload);
        JavaMailSender mailSender = mock(JavaMailSender.class);
        MimeMessage message = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(message);
        AuthTokenEnvelopeDecryptor decryptor = new AuthTokenEnvelopeDecryptor("", "test", objectMapper);
        EmailDeliverySender sender = new EmailDeliverySender(jdbcTemplate, objectMapper, decryptor, mailSender,
                "noreply@example.test", "mail.example.test", "https://web.example.test/");

        String messageId = sender.send(new EmailDeliveryRecord(deliveryId, eventId, userId,
                "AUTH_VERIFY_EMAIL", email, 1));
        org.mockito.ArgumentCaptor<MimeMessage> sentMessage = forClass(MimeMessage.class);
        verify(mailSender).send(sentMessage.capture());
        sentMessage.getValue().saveChanges();

        assertEquals("<" + deliveryId + "@mail.example.test>", messageId);
        assertEquals(messageId, sentMessage.getValue().getHeader("Message-ID", null));
        assertTrue(String.valueOf(sentMessage.getValue().getContent()).contains("https://web.example.test/verify-email?token=safe-test-token"));
    }

    private static String encrypt(String token, String eventId, String tokenId, String userId, String purpose,
            ObjectMapper objectMapper) throws Exception {
        byte[] iv = HEX.parseHex("0a0b0c0d0e0f101112131415");
        String aadText = "{\"eventId\":\"" + eventId + "\",\"purpose\":\"" + purpose
                + "\",\"tokenId\":\"" + tokenId + "\",\"userId\":\"" + userId + "\"}";
        byte[] aad = aadText.getBytes(StandardCharsets.UTF_8);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(HEX.parseHex(KEY), "AES"),
                new GCMParameterSpec(128, iv));
        cipher.updateAAD(aad);
        byte[] result = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));
        int tagStart = result.length - 16;
        return objectMapper.writeValueAsString(Map.of(
                "keyId", "v1", "iv", HEX.formatHex(iv),
                "ciphertext", HEX.formatHex(result, 0, tagStart),
                "tag", HEX.formatHex(result, tagStart, result.length), "aad", HEX.formatHex(aad)));
    }
}
