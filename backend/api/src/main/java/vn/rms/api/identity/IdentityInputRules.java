package vn.rms.api.identity;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import vn.rms.core.identity.IdentityAuthException;

final class IdentityInputRules {
    private IdentityInputRules() {
    }

    static String email(String value) {
        if (value == null) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Email is invalid");
        }
        String normalized = trimUnicode(value).toLowerCase(Locale.ROOT);
        if (normalized.length() > 254 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Email is invalid");
        }
        return normalized;
    }

    static String fullName(String value) {
        if (value == null) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Full name is required");
        }
        String normalized = Normalizer.normalize(trimUnicode(value), Normalizer.Form.NFC);
        int length = normalized.codePointCount(0, normalized.length());
        if (length < 1 || length > 120) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED",
                    "Full name must contain between 1 and 120 Unicode code points");
        }
        return normalized;
    }

    static void password(String value) {
        if (value == null) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED", "Password must be a string");
        }
        int codePoints = value.codePointCount(0, value.length());
        if (codePoints < 8) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED",
                    "Password must be at least 8 characters long");
        }
        if (value.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IdentityAuthException(400, "VALIDATION_FAILED",
                    "Password UTF-8 representation exceeds maximum allowed length of 72 bytes");
        }
    }

    private static String trimUnicode(String value) {
        int start = 0;
        int end = value.length();
        while (start < end) {
            int codePoint = value.codePointAt(start);
            if (!isWhitespace(codePoint)) {
                break;
            }
            start += Character.charCount(codePoint);
        }
        while (start < end) {
            int codePoint = value.codePointBefore(end);
            if (!isWhitespace(codePoint)) {
                break;
            }
            end -= Character.charCount(codePoint);
        }
        return value.substring(start, end);
    }

    private static boolean isWhitespace(int codePoint) {
        return Character.isWhitespace(codePoint) || Character.isSpaceChar(codePoint) || codePoint == 0xfeff;
    }
}
