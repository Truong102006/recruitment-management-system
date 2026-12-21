package vn.rms.api.identity;

public record EncryptedTokenEnvelope(String keyId, String iv, String ciphertext, String tag, String aad) {
}
