package vn.rms.worker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

class AuthTokenEnvelopeDecryptorTest {
    private static final String KEY = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    private static final HexFormat HEX = HexFormat.of();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void decryptsNestCompatibleEnvelopeOnlyForMatchingContext() throws Exception {
        String eventId = "f6d4cd37-e747-4e4f-a015-78fcf41d6d17";
        String tokenId = "a6a348c7-8993-451c-a5d2-dc435c72988c";
        String userId = "5788dc55-d531-43c4-9b39-d938a833c905";
        String purpose = "VERIFY_EMAIL";
        String token = "opaque-verification-token";
        String envelope = encrypt(token, eventId, tokenId, userId, purpose);
        AuthTokenEnvelopeDecryptor decryptor = new AuthTokenEnvelopeDecryptor("", "test", objectMapper);

        assertEquals(token, decryptor.decrypt(envelope, eventId, tokenId, userId, purpose));
        assertThrows(IllegalArgumentException.class,
                () -> decryptor.decrypt(envelope, eventId, tokenId, userId, "RESET_PASSWORD"));
    }

    @Test
    void rejectsEnvelopeBoundToDifferentEvent() throws Exception {
        String envelope = encrypt("token", "event-a", "token-id", "user-id", "RESET_PASSWORD");
        AuthTokenEnvelopeDecryptor decryptor = new AuthTokenEnvelopeDecryptor("", "test", objectMapper);

        assertThrows(IllegalArgumentException.class,
                () -> decryptor.decrypt(envelope, "event-b", "token-id", "user-id", "RESET_PASSWORD"));
    }

    private String encrypt(String token, String eventId, String tokenId, String userId, String purpose)
            throws Exception {
        byte[] key = HEX.parseHex(KEY);
        byte[] iv = HEX.parseHex("0102030405060708090a0b0c");
        String aadText = "{\"eventId\":\"" + eventId + "\",\"purpose\":\"" + purpose
                + "\",\"tokenId\":\"" + tokenId + "\",\"userId\":\"" + userId + "\"}";
        byte[] aad = aadText.getBytes(StandardCharsets.UTF_8);
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(key, "AES"), new GCMParameterSpec(128, iv));
        cipher.updateAAD(aad);
        byte[] encryptedAndTag = cipher.doFinal(token.getBytes(StandardCharsets.UTF_8));
        int split = encryptedAndTag.length - 16;
        return objectMapper.writeValueAsString(java.util.Map.of(
                "keyId", "v1",
                "iv", HEX.formatHex(iv),
                "ciphertext", HEX.formatHex(encryptedAndTag, 0, split),
                "tag", HEX.formatHex(encryptedAndTag, split, encryptedAndTag.length),
                "aad", HEX.formatHex(aad)));
    }
}
