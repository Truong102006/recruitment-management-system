package com.rms.rules;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/** A Java model of Lab 2 inputs; registration and login are separate in the API. */
public final class AuthRules {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private AuthRules() {}

    public static String validate(String email, String password, String fullName, String role,
                                  String status, boolean verified) {
        if (email == null) throw new IllegalArgumentException("Invalid email");
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalizedEmail).matches()) throw new IllegalArgumentException("Invalid email");
        if (password == null || password.codePointCount(0, password.length()) < 8 ||
            password.getBytes(StandardCharsets.UTF_8).length > 72) throw new IllegalArgumentException("Invalid password");
        if (role == null || !Set.of("CANDIDATE", "RECRUITER").contains(role)) throw new IllegalArgumentException("Invalid role");
        if (!"ACTIVE".equals(status) || !verified) throw new IllegalArgumentException("Account unavailable");
        if (fullName == null) throw new IllegalArgumentException("Invalid name");
        String name = Normalizer.normalize(fullName.strip(), Normalizer.Form.NFC);
        int length = name.codePointCount(0, name.length());
        if (length < 1 || length > 120) throw new IllegalArgumentException("Invalid name");
        return normalizedEmail;
    }
}
