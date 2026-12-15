package com.rms.rules;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class CohortStatisticsRules {
    public enum Role { RECRUITER, ADMIN, CANDIDATE }
    public record Job(String id, String company, Instant publishedAt) {}
    public record Application(String id, String jobId, Instant submittedAt) {}
    public record History(String applicationId, String status, Instant reachedAt) {}
    public record Report(long jobs, long denominator, long reached, Double rate) {}

    private CohortStatisticsRules() {}

    public static Report compute(
            Role role, Set<String> memberships, String company, String job, boolean drillDown,
            Instant from, Instant to, Instant asOf, String milestone,
            List<Job> jobs, List<Application> applications, List<History> history) {
        if (!from.isBefore(to) || Duration.between(from, to).compareTo(Duration.ofDays(366)) > 0) {
            throw new IllegalArgumentException("VALIDATION_FAILED");
        }
        if (drillDown || role == Role.CANDIDATE ||
                (role == Role.RECRUITER && (company == null || !memberships.contains(company)))) {
            throw new SecurityException("ACTION_FORBIDDEN");
        }
        var visibleJobs = jobs.stream()
                .filter(row -> company == null || row.company().equals(company))
                .filter(row -> job == null || row.id().equals(job)).toList();
        if (job != null && visibleJobs.isEmpty()) throw new SecurityException("RESOURCE_NOT_FOUND");
        var jobIds = visibleJobs.stream().map(Job::id).collect(Collectors.toSet());
        var cohort = applications.stream()
                .filter(application -> jobIds.contains(application.jobId()))
                .filter(application -> within(application.submittedAt(), from, to))
                .map(Application::id).collect(Collectors.toSet());
        long reached = history.stream().filter(row -> row.status().equals(milestone))
                .filter(row -> cohort.contains(row.applicationId()) && !row.reachedAt().isAfter(asOf))
                .map(History::applicationId).distinct().count();
        long published = visibleJobs.stream().filter(row -> within(row.publishedAt(), from, to)).count();
        return new Report(published, cohort.size(), reached, cohort.isEmpty() ? null : 100.0 * reached / cohort.size());
    }

    private static boolean within(Instant value, Instant from, Instant to) {
        return value != null && !value.isBefore(from) && value.isBefore(to);
    }
}
