package vn.rms.worker;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
public class AuthTokenEnvelopeDecryptor {
    private static final String DEVELOPMENT_KEY =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final HexFormat HEX = HexFormat.of();

    private final byte[] key;
    private final ObjectMapper objectMapper;

    public AuthTokenEnvelopeDecryptor(
            @Value("${AUTH_TOKEN_ENCRYPTION_KEY:}") String configuredKey,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment,
            ObjectMapper objectMapper) {
        String keyText = configuredKey == null || configuredKey.isBlank() ? DEVELOPMENT_KEY : configuredKey;
        if ("production".equalsIgnoreCase(environment) && (configuredKey == null || configuredKey.isBlank())) {
            throw new IllegalStateException("AUTH_TOKEN_ENCRYPTION_KEY is required in production");
        }
        if (keyText.matches("(?i)^[0-9a-f]{64}$")) {
            this.key = HEX.parseHex(keyText);
        } else {
            this.key = keyText.getBytes(StandardCharsets.UTF_8);
            if (this.key.length != 32) {
                throw new IllegalArgumentException("Encryption key must be 32 UTF-8 bytes or 64 hexadecimal characters");
            }
        }
        this.objectMapper = objectMapper;
    }

    public String decrypt(String envelopeJson, String eventId, String tokenId, String userId, String purpose) {
        try {
            JsonNode envelope = objectMapper.readTree(envelopeJson);
            if (!"v1".equals(envelope.path("keyId").asText())) {
                throw new IllegalArgumentException("Unsupported auth token encryption key id");
            }
            byte[] aad = HEX.parseHex(envelope.path("aad").asText());
            String expectedAad = "{\"eventId\":\"" + eventId + "\",\"purpose\":\"" + purpose
                    + "\",\"tokenId\":\"" + tokenId + "\",\"userId\":\"" + userId + "\"}";
            if (!MessageDigest.isEqual(aad, expectedAad.getBytes(StandardCharsets.UTF_8))) {
                throw new IllegalArgumentException("Auth token encryption context does not match");
            }
            byte[] ciphertext = HEX.parseHex(envelope.path("ciphertext").asText());
            byte[] tag = HEX.parseHex(envelope.path("tag").asText());
            byte[] encryptedAndTag = new byte[ciphertext.length + tag.length];
            System.arraycopy(ciphertext, 0, encryptedAndTag, 0, ciphertext.length);
            System.arraycopy(tag, 0, encryptedAndTag, ciphertext.length, tag.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, HEX.parseHex(envelope.path("iv").asText())));
            cipher.updateAAD(aad);
            return new String(cipher.doFinal(encryptedAndTag), StandardCharsets.UTF_8);
        } catch (RuntimeException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new IllegalStateException("Could not decrypt auth mail token", exception);
        }
    }
}
