package vn.rms.core.application;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationModels.ApplicationView;
import vn.rms.core.application.ApplicationModels.CandidateAccount;
import vn.rms.core.application.ApplicationModels.CandidateSnapshot;
import vn.rms.core.application.ApplicationModels.CvChangeRequest;
import vn.rms.core.application.ApplicationModels.HistoryView;
import vn.rms.core.application.ApplicationModels.IdempotencyClaim;
import vn.rms.core.application.ApplicationModels.Page;
import vn.rms.core.application.ApplicationModels.PendingCvChange;
import vn.rms.core.application.ApplicationModels.RecruiterGrant;
import vn.rms.core.application.ApplicationModels.SubmissionContext;

public interface ApplicationRepository {
    Optional<CandidateAccount> findCandidate(UUID userId, boolean lock);

    RecruiterGrant requireRecruiter(UUID userId, UUID companyId, boolean lock);

    SubmissionContext lockSubmissionJob(UUID jobId, UUID candidateId);

    void requireReadyCv(UUID candidateId, UUID cvId, boolean lock);

    boolean candidateProfileExists(UUID candidateId);

    Page<ApplicationView> listCandidate(UUID candidateId, int page, int pageSize);

    Page<ApplicationView> listCompany(UUID companyId, int page, int pageSize, UUID jobId,
            String status, String query);

    Optional<ApplicationScope> scope(UUID applicationId, boolean lock);

    Optional<ApplicationView> one(UUID applicationId);

    List<HistoryView> history(UUID applicationId);

    Optional<PendingCvChange> pendingCvChange(UUID applicationId);

    Optional<CvChangeRequest> findCvRequest(UUID requestId, boolean lock);

    Optional<CvChangeRequest> pendingCvRequest(UUID applicationId, boolean lock);

    IdempotencyClaim claimIdempotency(UUID userId, String operation, String key, String requestHash);

    void completeIdempotency(UUID userId, String operation, String key, String requestHash,
            UUID resourceId, int responseCode);

    void createSubmitted(UUID applicationId, UUID jobId, UUID candidateId, UUID cvId,
            CandidateSnapshot snapshot, String coverLetter);

    void appendHistory(UUID applicationId, UUID candidateId, UUID actorId, String actorType,
            String eventType, String fromStatus, String toStatus, UUID oldCvId, UUID newCvId,
            String reason, String publicMessage, int aggregateVersion);

    void appendEvent(String aggregateType, UUID aggregateId, String eventType,
            int aggregateVersion, Object payload);

    void createCvChangeRequest(UUID requestId, UUID applicationId, UUID candidateId, UUID newCvId,
            UUID baseCvId, int applicationVersion);

    void replaceCv(UUID applicationId, int version, UUID oldCvId, UUID newCvId);

    void decideCvChangeRequest(UUID requestId, int version, String decision, UUID reviewerId,
            String reason);

    void cancelPendingCv(UUID applicationId);

    boolean readyForHire(UUID applicationId);

    boolean hasConfirmedInterview(UUID applicationId);

    void publishResult(UUID applicationId, int version, String result, String message);

    void changeStatus(UUID applicationId, int version, String fromStatus, String toStatus);

    List<UUID> interviewUserIds(UUID applicationId);

    void lockUsers(List<UUID> userIds);

    void lockCompany(UUID companyId);

    String requireCompanyApproved(UUID companyId);

    void cancelOpenInterviews(UUID applicationId, UUID actorId, String reason);
}
