package vn.rms.adapters.cv;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.time.Clock;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Immutable local storage with path containment and short-lived HMAC signed downloads. */
public final class LocalCvObjectStore implements CvObjectStore {
    private static final int MAX_TTL_SECONDS = 300;
    private final Path root;
    private final byte[] signingSecret;
    private final String publicBaseUrl;
    private final Clock clock;
    private final ObjectMapper mapper = new ObjectMapper();

    public LocalCvObjectStore(Path root, String signingSecret, String publicBaseUrl) {
        this(root, signingSecret, publicBaseUrl, Clock.systemUTC());
    }

    LocalCvObjectStore(Path root, String signingSecret, String publicBaseUrl, Clock clock) {
        if (signingSecret == null || signingSecret.length() < 16) {
            throw new IllegalArgumentException("CV signing secret must contain at least 16 characters");
        }
        this.root = root.toAbsolutePath().normalize();
        this.signingSecret = signingSecret.getBytes(StandardCharsets.UTF_8);
        this.publicBaseUrl = publicBaseUrl == null ? "" : publicBaseUrl.replaceAll("/+$", "");
        this.clock = clock;
    }

    @Override
    public String putNew(String objectKey, byte[] bytes) {
        if (bytes == null || bytes.length < 1 || bytes.length > 10_485_760) {
            throw new IllegalArgumentException("CV object size is outside the allowed range");
        }
        String versionId = UUID.randomUUID().toString();
        Path target = resolve(objectKey, versionId);
        try {
            Files.createDirectories(target.getParent());
            Files.write(target, bytes, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
            return versionId;
        } catch (IOException exception) {
            throw new IllegalStateException("Could not write CV object", exception);
        }
    }

    @Override
    public byte[] readVersion(String objectKey, String versionId) {
        try {
            Path source = resolve(objectKey, versionId);
            long size = Files.size(source);
            if (size < 1 || size > 10_485_760) {
                throw new IllegalStateException("CV object size is outside the allowed range");
            }
            try (var stream = Files.newInputStream(source)) {
                byte[] bytes = stream.readNBytes(10_485_761);
                if (bytes.length < 1 || bytes.length > 10_485_760) {
                    throw new IllegalStateException("CV object size is outside the allowed range");
                }
                return bytes;
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read CV object", exception);
        }
    }

    @Override
    public void deleteVersion(String objectKey, String versionId) {
        try {
            Files.deleteIfExists(resolve(objectKey, versionId));
        } catch (IOException exception) {
            throw new IllegalStateException("Could not delete CV object", exception);
        }
    }

    @Override
    public String signedDownload(String objectKey, String versionId, int seconds) {
        resolve(objectKey, versionId);
        int ttl = Math.max(1, Math.min(MAX_TTL_SECONDS, seconds));
        long expiresAt = clock.millis() + ttl * 1000L;
        java.util.Map<String, Object> tokenBody = new java.util.LinkedHashMap<>();
        tokenBody.put("k", objectKey);
        tokenBody.put("v", versionId);
        tokenBody.put("exp", expiresAt);
        String payload = Base64.getUrlEncoder().withoutPadding().encodeToString(
                mapper.writeValueAsBytes(tokenBody));
        return publicBaseUrl + "/api/cv/signed/" + payload + "." + signature(payload);
    }

    @Override
    public Optional<SignedObject> verifySignedDownload(String token) {
        if (token == null || token.isBlank()) return Optional.empty();
        int delimiter = token.indexOf('.');
        if (delimiter <= 0 || delimiter != token.lastIndexOf('.')) return Optional.empty();
        String payload = token.substring(0, delimiter);
        byte[] provided = token.substring(delimiter + 1).getBytes(StandardCharsets.US_ASCII);
        byte[] expected = signature(payload).getBytes(StandardCharsets.US_ASCII);
        if (!MessageDigest.isEqual(provided, expected)) return Optional.empty();
        try {
            JsonNode fields = mapper.readTree(Base64.getUrlDecoder().decode(payload));
            JsonNode key = fields.path("k");
            JsonNode version = fields.path("v");
            JsonNode expiry = fields.path("exp");
            if (!key.isTextual() || !version.isTextual() || !expiry.isNumber()
                    || expiry.asLong() <= clock.millis()) {
                return Optional.empty();
            }
            resolve(key.asText(), version.asText());
            return Optional.of(new SignedObject(key.asText(), version.asText()));
        } catch (RuntimeException invalid) {
            return Optional.empty();
        }
    }

    private Path resolve(String objectKey, String versionId) {
        if (objectKey == null || objectKey.isBlank() || objectKey.indexOf('\0') >= 0
                || objectKey.startsWith("/") || objectKey.startsWith("\\")
                || versionId == null || !versionId.matches("[a-zA-Z0-9._-]+")
                || versionId.equals(".") || versionId.equals("..")) {
            throw new IllegalArgumentException("Invalid CV object identity");
        }
        String[] segments = objectKey.split("/", -1);
        Path target = root;
        for (String segment : segments) {
            if (segment.isBlank() || segment.equals(".") || segment.equals("..") || segment.contains("\\")) {
                throw new IllegalArgumentException("Invalid CV object key");
            }
            target = target.resolve(segment);
        }
        target = target.resolve(versionId + ".bin").normalize();
        if (!target.startsWith(root)) throw new IllegalArgumentException("CV object path escapes storage root");
        return target;
    }

    private String signature(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(signingSecret, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(
                    mac.doFinal(payload.getBytes(StandardCharsets.US_ASCII)));
        } catch (Exception exception) {
            throw new IllegalStateException("Could not sign CV URL", exception);
        }
    }
}
