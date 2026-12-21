package vn.rms.core.application;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public final class ApplicationModels {
    private ApplicationModels() {
    }

    public record CandidateAccount(UUID userId, String name, String email, String status,
            Instant emailVerifiedAt, boolean candidateRole, boolean profileExists, String phone, String headline) {
    }

    public record RecruiterGrant(UUID companyId, String permission) {
    }

    public record ApplicationScope(UUID id, UUID candidateId, UUID jobId, UUID companyId, String status,
            int version, UUID originalCvVersionId, UUID currentCvVersionId) {
    }

    public record CandidateSnapshot(String name, String email, String phone, String headline) {
    }

    public record ApplicationView(UUID applicationId, UUID jobId, String status, int version,
            UUID originalCvVersionId, UUID currentCvVersionId, CandidateSnapshot candidateSnapshot,
            String coverLetter, Instant submittedAt, Instant updatedAt, String resultMessage,
            Instant resultPublishedAt) {
    }

    public record HistoryView(UUID id, String eventType, String fromStatus, String toStatus,
            UUID oldCvId, UUID newCvId, String publicMessage, Instant createdAt, int aggregateVersion) {
    }

    public record PendingCvChange(UUID requestId, int requestVersion, UUID newCvId,
            String newCvName, Instant createdAt) {
    }

    public record Page<T>(List<T> data, Meta meta) {
    }

    public record Meta(int page, int pageSize, long total) {
    }

    public record Mutation(UUID applicationId, String status, int version) {
    }

    public record CvChangeRequest(UUID id, UUID applicationId, UUID candidateId, UUID newCvId,
            UUID baseCvId, String status, int version) {
    }

    public record IdempotencyClaim(String kind, UUID resourceId, Integer responseCode) {
    }

    public record SubmissionContext(UUID jobId, UUID companyId) {
    }
}
