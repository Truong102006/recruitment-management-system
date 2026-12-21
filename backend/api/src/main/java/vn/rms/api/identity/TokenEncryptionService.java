package vn.rms.api.identity;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TokenEncryptionService {
    private static final String DEVELOPMENT_KEY =
            "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final HexFormat HEX = HexFormat.of();

    private final byte[] key;

    public TokenEncryptionService(
            @Value("${AUTH_TOKEN_ENCRYPTION_KEY:}") String configuredKey,
            @Value("${RMS_ENV:${NODE_ENV:development}}") String environment) {
        String keyText = configuredKey == null || configuredKey.isBlank() ? DEVELOPMENT_KEY : configuredKey;
        if ("production".equalsIgnoreCase(environment) && (configuredKey == null || configuredKey.isBlank())) {
            throw new IllegalStateException("AUTH_TOKEN_ENCRYPTION_KEY is required in production");
        }
        if (keyText.matches("(?i)^[0-9a-f]{64}$")) {
            this.key = HEX.parseHex(keyText);
        } else {
            this.key = keyText.getBytes(StandardCharsets.UTF_8);
            if (this.key.length != 32) {
                throw new IllegalArgumentException(
                        "Encryption key must be 32 UTF-8 bytes or 64 hexadecimal characters");
            }
        }
    }

    public EncryptedTokenEnvelope encrypt(String plainText, String tokenId, String userId,
            String purpose, String eventId) {
        try {
            byte[] iv = new byte[12];
            RANDOM.nextBytes(iv);
            String aad = "{\"eventId\":\"" + eventId + "\",\"purpose\":\"" + purpose
                    + "\",\"tokenId\":\"" + tokenId + "\",\"userId\":\"" + userId + "\"}";
            byte[] aadBytes = aad.getBytes(StandardCharsets.UTF_8);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
            cipher.updateAAD(aadBytes);
            byte[] encryptedAndTag = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
            int tagStart = encryptedAndTag.length - 16;
            return new EncryptedTokenEnvelope("v1", HEX.formatHex(iv),
                    HEX.formatHex(encryptedAndTag, 0, tagStart), HEX.formatHex(encryptedAndTag, tagStart,
                            encryptedAndTag.length), HEX.formatHex(aadBytes));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not encrypt auth token", exception);
        }
    }

    public String decrypt(EncryptedTokenEnvelope envelope, String tokenId, String userId,
            String purpose, String eventId) {
        if (!"v1".equals(envelope.keyId())) {
            throw new IllegalArgumentException("Unsupported auth token encryption key id");
        }
        try {
            String expectedAad = "{\"eventId\":\"" + eventId + "\",\"purpose\":\"" + purpose
                    + "\",\"tokenId\":\"" + tokenId + "\",\"userId\":\"" + userId + "\"}";
            byte[] aadBytes = expectedAad.getBytes(StandardCharsets.UTF_8);
            if (!HEX.formatHex(aadBytes).equals(envelope.aad())) {
                throw new IllegalArgumentException("Auth token encryption context does not match");
            }
            byte[] ciphertext = HEX.parseHex(envelope.ciphertext());
            byte[] tag = HEX.parseHex(envelope.tag());
            byte[] encryptedAndTag = new byte[ciphertext.length + tag.length];
            System.arraycopy(ciphertext, 0, encryptedAndTag, 0, ciphertext.length);
            System.arraycopy(tag, 0, encryptedAndTag, ciphertext.length, tag.length);
            Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                    new GCMParameterSpec(128, HEX.parseHex(envelope.iv())));
            cipher.updateAAD(aadBytes);
            return new String(cipher.doFinal(encryptedAndTag), StandardCharsets.UTF_8);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not decrypt auth token", exception);
        }
    }
}
