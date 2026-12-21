package com.rms.rules;

import java.text.Normalizer;
import java.time.Instant;
import java.util.Locale;
import java.util.Set;

/** A Java model for the Lab 2 matrix; production rules remain in the NestJS application. */
public final class JobPublicationRules {
    private JobPublicationRules() {}

    public record Job(String title, String description, String location, int headcount,
                      Double salaryMin, Double salaryMax, String currency,
                      Instant deadline, String companyStatus) {}

    private static void text(String value, int min, int max) {
        if (value == null) throw new IllegalArgumentException("Required text");
        String normalized = Normalizer.normalize(value.strip(), Normalizer.Form.NFC);
        int length = normalized.codePointCount(0, normalized.length());
        if (length < min || length > max) throw new IllegalArgumentException("Invalid text length");
    }

    public static void validate(Job job, Instant now) {
        if (job == null || now == null) throw new IllegalArgumentException("Missing input");
        text(job.title(), 10, 150);
        text(job.description(), 100, 10000);
        text(job.location(), 1, 255);
        if (job.headcount() < 1 || job.headcount() > 100) throw new IllegalArgumentException("Invalid headcount");
        boolean hasCurrency = job.currency() != null && !job.currency().isBlank();
        if (job.salaryMin() != null || job.salaryMax() != null || hasCurrency) {
            if (job.salaryMin() == null || job.salaryMax() == null || !hasCurrency ||
                !Set.of("VND", "USD").contains(job.currency().strip().toUpperCase(Locale.ROOT)) ||
                !Double.isFinite(job.salaryMin()) || !Double.isFinite(job.salaryMax()) ||
                job.salaryMin() < 0 || job.salaryMax() < 0 || job.salaryMin() > job.salaryMax()) {
                throw new IllegalArgumentException("Invalid salary");
            }
        }
        if (job.deadline() == null || !job.deadline().isAfter(now)) throw new IllegalArgumentException("Invalid deadline");
        if (!"APPROVED".equals(job.companyStatus())) throw new IllegalArgumentException("Company not approved");
    }
}
