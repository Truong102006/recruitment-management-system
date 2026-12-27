package vn.rms.api.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.rms.core.application.ApplicationException;
import vn.rms.core.application.ApplicationModels.ApplicationScope;
import vn.rms.core.application.ApplicationModels.ApplicationView;
import vn.rms.core.application.ApplicationModels.CandidateAccount;
import vn.rms.core.application.ApplicationModels.CandidateSnapshot;
import vn.rms.core.application.ApplicationModels.CvChangeRequest;
import vn.rms.core.application.ApplicationModels.IdempotencyClaim;
import vn.rms.core.application.ApplicationModels.Mutation;
import vn.rms.core.application.ApplicationModels.Page;
import vn.rms.core.application.ApplicationModels.PendingCvChange;
import vn.rms.core.application.ApplicationModels.RecruiterGrant;
import vn.rms.core.application.ApplicationRepository;
import vn.rms.core.application.ApplicationRules;

@Service
public class ApplicationService {
    private final ApplicationRepository repository;

    public ApplicationService(ApplicationRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<ApplicationView> list(UUID actorId, String companyIdValue, String jobIdValue, String status,
            String query, int page, int pageSize) {
        vn.rms.core.application.ApplicationRules.validatePage(page, pageSize);
        String validatedStatus = vn.rms.core.application.ApplicationRules.validateStatus(status);
        if (query != null && query.length() > 120) throw ApplicationException.validation("Query is too long");
        if (companyIdValue == null) {
            requireActiveCandidate(actorId, false);
            return repository.listCandidate(actorId, page, pageSize);
        }
        UUID companyId = uuid(companyIdValue, "companyId");
        UUID jobId = jobIdValue == null ? null : uuid(jobIdValue, "jobId");
        repository.requireRecruiter(actorId, companyId, false);
        return repository.listCompany(companyId, page, pageSize, jobId, validatedStatus, query);
    }

    @Transactional(readOnly = true)
    public ApplicationView one(UUID actorId, String applicationIdValue, String companyIdValue) {
        UUID applicationId = uuid(applicationIdValue, "id");
        ApplicationScope scope = requireScope(applicationId, false);
        authorizeRead(actorId, scope, companyIdValue);
        return repository.one(applicationId).orElseThrow(() -> ApplicationException.notFound("Application not found"));
    }

    @Transactional(readOnly = true)
    public List<vn.rms.core.application.ApplicationModels.HistoryView> history(
            UUID actorId, String applicationIdValue, String companyIdValue) {
        UUID applicationId = uuid(applicationIdValue, "id");
        ApplicationScope scope = requireScope(applicationId, false);
        authorizeRead(actorId, scope, companyIdValue);
        return repository.history(applicationId);
    }

    @Transactional(readOnly = true)
    public PendingCvChange pendingCvChange(UUID actorId, String applicationIdValue, String companyIdValue) {
        UUID applicationId = uuid(applicationIdValue, "id");
        ApplicationScope scope = requireScope(applicationId, false);
        authorizeRead(actorId, scope, companyIdValue);
        return repository.pendingCvChange(applicationId).orElse(null);
    }

    @Transactional
    public ApplicationView submit(UUID actorId, String jobIdValue, String cvIdValue,
            String coverLetterValue, String idempotencyKey) {
        UUID jobId = uuid(jobIdValue, "id");
        UUID cvId = uuid(cvIdValue, "cvId");
        vn.rms.core.application.ApplicationRules.validateIdempotencyKey(idempotencyKey);
        String coverLetter = vn.rms.core.application.ApplicationRules.normalizeCoverLetter(coverLetterValue);
        CandidateAccount candidate = requireActiveCandidate(actorId, true);
        String operation = "application.submit";
        String requestHash = requestHash(operation, jobIdValue,
                "\"coverLetter\":" + jsonValue(coverLetter) + ",\"cvId\":" + jsonValue(cvIdValue));
        IdempotencyClaim claim = repository.claimIdempotency(actorId, operation, idempotencyKey, requestHash);
        if ("conflict".equals(claim.kind())) throw idempotencyConflict("IDEMPOTENCY_CONFLICT");
        if ("in_progress".equals(claim.kind())) throw idempotencyConflict("REQUEST_IN_PROGRESS");
        if ("replay".equals(claim.kind())) {
            return repository.one(claim.resourceId()).orElseThrow(
                    () -> ApplicationException.conflict("STATE_CONFLICT", "Submission replay target is missing"));
        }

        vn.rms.core.application.ApplicationModels.SubmissionContext job = repository.lockSubmissionJob(jobId, actorId);
        repository.requireReadyCv(actorId, cvId, true);
        if (!repository.candidateProfileExists(actorId)) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Candidate profile is missing");
        }
        UUID applicationId = UUID.randomUUID();
        CandidateSnapshot snapshot = new CandidateSnapshot(candidate.name(), candidate.email(),
                candidate.phone(), candidate.headline());
        repository.createSubmitted(applicationId, job.jobId(), actorId, cvId, snapshot, coverLetter);
        repository.appendHistory(applicationId, actorId, actorId, "USER", "SUBMIT", null, "SUBMITTED",
                null, cvId, null, null, 0);
        repository.appendEvent("APPLICATION", applicationId, "application.submitted", 0,
                Map.of("applicationId", applicationId.toString()));
        repository.completeIdempotency(actorId, operation, idempotencyKey, requestHash, applicationId, 201);
        return repository.one(applicationId).orElseThrow(
                () -> ApplicationException.conflict("STATE_CONFLICT", "Submitted application could not be read"));
    }

    @Transactional
    public CvChangeStart requestCvChange(UUID actorId, String applicationIdValue, String cvIdValue,
            int expectedVersion, String idempotencyKey) {
        UUID applicationId = uuid(applicationIdValue, "id");
        UUID newCvId = uuid(cvIdValue, "newCvId");
        vn.rms.core.application.ApplicationRules.validateIdempotencyKey(idempotencyKey);
        CandidateAccount candidate = requireActiveCandidate(actorId, true);
        ApplicationScope initial = requireScope(applicationId, false);
        assertCandidateOwnership(actorId, candidate.userId(), initial.candidateId());
        String operation = "application.cv_change";
        String requestHash = requestHash(operation, applicationIdValue,
                "\"newCvId\":" + jsonValue(cvIdValue) + ",\"version\":" + expectedVersion);
        IdempotencyClaim claim = repository.claimIdempotency(actorId, operation, idempotencyKey, requestHash);
        if ("conflict".equals(claim.kind())) throw idempotencyConflict("IDEMPOTENCY_CONFLICT");
        if ("in_progress".equals(claim.kind())) throw idempotencyConflict("REQUEST_IN_PROGRESS");
        if ("replay".equals(claim.kind())) {
            boolean isRequest = Integer.valueOf(202).equals(claim.responseCode());
            return new CvChangeStart(isRequest ? "request" : "direct", claim.resourceId(), true);
        }

        repository.lockCompany(initial.companyId());
        if (!"APPROVED".equals(companyApprovalStatus(initial.companyId()))) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Company is unavailable");
        }
        ApplicationScope locked = requireScope(applicationId, true);
        assertSameScope(initial, locked);
        boolean pending = repository.pendingCvRequest(applicationId, true).isPresent();
        repository.requireReadyCv(candidate.userId(), newCvId, true);
        boolean direct = vn.rms.core.application.ApplicationRules.directCvReplace(locked.status(), newCvId,
                locked.currentCvVersionId(), expectedVersion, locked.version(), pending);
        if (direct) {
            int nextVersion = locked.version() + 1;
            repository.replaceCv(applicationId, locked.version(), locked.currentCvVersionId(), newCvId);
            repository.appendHistory(applicationId, locked.candidateId(), actorId, "USER", "CV_REPLACED",
                    locked.status(), locked.status(), locked.currentCvVersionId(), newCvId, null, null, nextVersion);
            repository.appendEvent("APPLICATION", applicationId, "application.cv_replaced", nextVersion,
                    Map.of("applicationId", applicationId.toString()));
            repository.completeIdempotency(actorId, operation, idempotencyKey, requestHash, applicationId, 200);
            return new CvChangeStart("direct", applicationId, false);
        }

        UUID requestId = UUID.randomUUID();
        repository.createCvChangeRequest(requestId, applicationId, candidate.userId(), newCvId,
                locked.currentCvVersionId(), locked.version());
        repository.appendEvent("APPLICATION", applicationId, "application.cv_change_requested", locked.version(),
                Map.of("applicationId", applicationId.toString()));
        repository.completeIdempotency(actorId, operation, idempotencyKey, requestHash, requestId, 202);
        return new CvChangeStart("request", requestId, false);
    }

    @Transactional
    public CvChangeReview reviewCvChange(UUID actorId, String requestIdValue, int applicationVersion,
            int requestVersion, String decision, String reasonValue) {
        UUID requestId = uuid(requestIdValue, "id");
        if (!"APPROVE".equals(decision) && !"REJECT".equals(decision)) {
            throw ApplicationException.validation("Invalid CV change decision");
        }
        CvChangeRequest initialRequest = repository.findCvRequest(requestId, false)
                .orElseThrow(() -> ApplicationException.notFound("CV request not found"));
        ApplicationScope initial = requireScope(initialRequest.applicationId(), false);
        repository.lockUsers(List.of(actorId, initial.candidateId()));
        repository.requireRecruiter(actorId, initial.companyId(), true);
        ApplicationScope locked = requireScope(initial.id(), true);
        assertSameScope(initial, locked);
        CvChangeRequest pending = repository.pendingCvRequest(initial.id(), true)
                .filter(item -> item.id().equals(requestId))
                .orElseThrow(() -> ApplicationException.conflict("STATE_CONFLICT", "CV request is no longer pending"));
        vn.rms.core.application.ApplicationRules.validateCvReview(initial.id(), initial.candidateId(), locked.status(),
                pending, applicationVersion, locked.version(), requestVersion, locked.currentCvVersionId());
        int nextRequestVersion = pending.version() + 1;
        if ("REJECT".equals(decision)) {
            String reason = vn.rms.core.application.ApplicationRules.normalizeRequiredText(reasonValue, 3000);
            repository.decideCvChangeRequest(requestId, pending.version(), "REJECTED", actorId, reason);
            repository.appendEvent("APPLICATION", locked.id(), "application.cv_change_rejected", locked.version(),
                    Map.of("applicationId", locked.id().toString()));
            return new CvChangeReview("REJECTED", locked.version(), nextRequestVersion);
        }
        repository.requireReadyCv(locked.candidateId(), pending.newCvId(), true);
        int nextApplicationVersion = locked.version() + 1;
        repository.replaceCv(locked.id(), locked.version(), locked.currentCvVersionId(), pending.newCvId());
        repository.decideCvChangeRequest(requestId, pending.version(), "APPROVED", actorId, null);
        repository.appendHistory(locked.id(), locked.candidateId(), actorId, "USER", "CV_REPLACED",
                locked.status(), locked.status(), locked.currentCvVersionId(), pending.newCvId(), null, null,
                nextApplicationVersion);
        repository.appendEvent("APPLICATION", locked.id(), "application.cv_replaced", nextApplicationVersion,
                Map.of("applicationId", locked.id().toString()));
        return new CvChangeReview("APPROVED", nextApplicationVersion, nextRequestVersion);
    }

    @Transactional
    public Mutation review(UUID actorId, String applicationIdValue, String status, int expectedVersion) {
        UUID applicationId = uuid(applicationIdValue, "id");
        if (!Set.of("SCREENING", "SHORTLISTED").contains(status)) {
            throw ApplicationException.validation("Invalid application review status");
        }
        ApplicationScope initial = requireScope(applicationId, false);
        repository.lockUsers(List.of(actorId, initial.candidateId()));
        repository.requireRecruiter(actorId, initial.companyId(), true);
        ApplicationScope locked = requireScope(applicationId, true);
        assertSameScope(initial, locked);
        String next = vn.rms.core.application.ApplicationRules.reviewTarget(
                locked.status(), status, expectedVersion, locked.version());
        int nextVersion = locked.version() + 1;
        if ("SCREENING".equals(locked.status()) && !"SCREENING".equals(next)) {
            repository.cancelPendingCv(applicationId);
        }
        repository.changeStatus(applicationId, locked.version(), locked.status(), next);
        repository.appendHistory(applicationId, locked.candidateId(), actorId, "USER", "STATUS_CHANGE",
                locked.status(), next, null, null, null, null, nextVersion);
        repository.appendEvent("APPLICATION", applicationId, "application.status_changed", nextVersion,
                Map.of("applicationId", applicationId.toString()));
        return new Mutation(applicationId, next, nextVersion);
    }

    @Transactional
    public Mutation withdraw(UUID actorId, String applicationIdValue, int expectedVersion) {
        UUID applicationId = uuid(applicationIdValue, "id");
        ApplicationScope initial = requireScope(applicationId, false);
        List<UUID> lockUsers = new ArrayList<>(List.of(actorId, initial.candidateId()));
        lockUsers.addAll(repository.interviewUserIds(applicationId));
        repository.lockUsers(lockUsers);
        CandidateAccount candidate = requireActiveCandidate(actorId, true);
        assertCandidateOwnership(actorId, candidate.userId(), initial.candidateId());
        repository.lockCompany(initial.companyId());
        ApplicationScope locked = requireScope(applicationId, true);
        assertSameScope(initial, locked);
        vn.rms.core.application.ApplicationRules.validateWithdraw(locked.status(), expectedVersion, locked.version());
        repository.cancelOpenInterviews(applicationId, actorId, "WITHDRAWN");
        if ("SCREENING".equals(locked.status())) repository.cancelPendingCv(applicationId);
        int nextVersion = locked.version() + 1;
        repository.changeStatus(applicationId, locked.version(), locked.status(), "WITHDRAWN");
        repository.appendHistory(applicationId, locked.candidateId(), actorId, "USER", "WITHDRAW",
                locked.status(), "WITHDRAWN", null, null, null, null, nextVersion);
        repository.appendEvent("APPLICATION", applicationId, "application.withdrawn", nextVersion,
                Map.of("applicationId", applicationId.toString()));
        return new Mutation(applicationId, "WITHDRAWN", nextVersion);
    }

    public record ResultPreview(String result, String publicMessage) {}

    @Transactional(readOnly = true)
    public ResultPreview preview(UUID actor, String id, ResultRequest body) {
        ApplicationScope app = requireScope(uuid(id, "id"), false);
        repository.requireRecruiter(actor, app.companyId(), false);
        ResultRequest input = body.normalized();
        validatePublication(app, input);
        return new ResultPreview(input.result(), input.publicMessage());
    }

    private int validatePublication(ApplicationScope app, ResultRequest input) {
        int next = ApplicationRules.expectVersion(input.version(), app.version());
        if (Set.of("HIRED", "REJECTED", "WITHDRAWN").contains(app.status())) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Application is already closed");
        }
        if ("HIRED".equals(input.result())) {
            if (!"INTERVIEWED".equals(app.status()) || !repository.readyForHire(app.id())) {
                throw ApplicationException.conflict("STATE_CONFLICT", "Finish interviews and evaluations first");
            }
        } else if (repository.hasConfirmedInterview(app.id())) {
            throw ApplicationException.conflict("STATE_CONFLICT", "Resolve the confirmed interview first");
        }
        return next;
    }

    @Transactional
    public ApplicationView publish(UUID actor, String id, ResultRequest body, String suppliedKey) {
        UUID appId = uuid(id, "id");
        ApplicationScope initial = requireScope(appId, false);
        List<UUID> users = new ArrayList<>(repository.interviewUserIds(appId));
        users.add(actor);
        users.add(initial.candidateId());
        repository.lockUsers(users);
        repository.requireRecruiter(actor, initial.companyId(), true);
        ApplicationScope app = requireScope(appId, true);
        assertSameScope(initial, app);
        ResultRequest input = body.normalized();
        String operation = "application.publish_result";
        String hash = requestHash(operation, appId.toString(),
                "\"internalReason\":" + jsonValue(input.internalReason()) + ",\"publicMessage\":"
                + jsonValue(input.publicMessage()) + ",\"result\":" + jsonValue(input.result())
                + ",\"version\":" + input.version());
        String key = suppliedKey == null ? "ui23-" + hash : suppliedKey;
        ApplicationRules.validateIdempotencyKey(key);
        IdempotencyClaim claim = repository.claimIdempotency(actor, operation, key, hash);
        if ("conflict".equals(claim.kind())) throw idempotencyConflict("IDEMPOTENCY_CONFLICT");
        if ("in_progress".equals(claim.kind())) throw idempotencyConflict("REQUEST_IN_PROGRESS");
        if (!"replay".equals(claim.kind())) {
            int next = validatePublication(app, input);
            if ("REJECTED".equals(input.result())) {
                repository.cancelOpenInterviews(appId, actor, "RESULT_REJECTED");
            }
            if ("SCREENING".equals(app.status())) repository.cancelPendingCv(appId);
            repository.publishResult(appId, app.version(), input.result(), input.publicMessage());
            repository.appendHistory(appId, app.candidateId(), actor, "USER", "RESULT_PUBLISHED",
                    app.status(), input.result(), null, null, input.internalReason(), input.publicMessage(), next);
            repository.appendEvent("APPLICATION", appId, "application.result_published", next,
                    Map.of("applicationId", appId.toString()));
            repository.completeIdempotency(actor, operation, key, hash, appId, 200);
        }
        return repository.one(appId).orElseThrow(() -> ApplicationException.notFound("Application not found"));
    }

    private CandidateAccount requireActiveCandidate(UUID userId, boolean lock) {
        CandidateAccount candidate = repository.findCandidate(userId, lock)
                .orElseThrow(() -> ApplicationException.notFound("User not found"));
        if (!"ACTIVE".equals(candidate.status())) throw ApplicationException.forbidden("User account is locked");
        if (candidate.emailVerifiedAt() == null) throw new ApplicationException(403, "EMAIL_NOT_VERIFIED", "Email verification required");
        if (!candidate.candidateRole()) throw ApplicationException.forbidden("User is not a candidate");
        return candidate;
    }

    private ApplicationScope requireScope(UUID applicationId, boolean lock) {
        return repository.scope(applicationId, lock).orElseThrow(
                () -> ApplicationException.notFound("Application not found"));
    }

    private void authorizeRead(UUID actorId, ApplicationScope scope, String companyIdValue) {
        if (companyIdValue != null) {
            UUID companyId = uuid(companyIdValue, "companyId");
            RecruiterGrant grant = repository.requireRecruiter(actorId, companyId, false);
            if (!scope.companyId().equals(grant.companyId())) throw ApplicationException.notFound("Application not found");
            return;
        }
        CandidateAccount candidate = requireActiveCandidate(actorId, false);
        assertCandidateOwnership(actorId, candidate.userId(), scope.candidateId());
    }

    private void assertCandidateOwnership(UUID actorId, UUID verifiedId, UUID applicationCandidateId) {
        if (!actorId.equals(verifiedId)) throw ApplicationException.forbidden("Candidate identity is not verified");
        if (!applicationCandidateId.equals(verifiedId)) throw ApplicationException.notFound("Application was not found");
    }

    private void assertSameScope(ApplicationScope initial, ApplicationScope locked) {
        if (!initial.candidateId().equals(locked.candidateId()) || !initial.companyId().equals(locked.companyId())) {
            throw ApplicationException.notFound("Application scope changed");
        }
    }

    private UUID uuid(String value, String field) {
        return vn.rms.core.application.ApplicationRules.uuidV4(value, field);
    }

    private String companyApprovalStatus(UUID companyId) {
        // requireRecruiter is deliberately not used here because CV-change belongs to the candidate.
        return repository.requireCompanyApproved(companyId);
    }

    private ApplicationException idempotencyConflict(String code) {
        String mapped = "IDEMPOTENCY_CONFLICT".equals(code) ? "IDEMPOTENCY_CONFLICT" : code;
        return ApplicationException.conflict(mapped, "REQUEST_IN_PROGRESS".equals(code)
                ? "Request is in progress" : "Idempotency request conflict");
    }

    private String requestHash(String operation, String target, String payloadMembers) {
        String canonical = "{\"operation\":" + jsonValue(operation) + ",\"payload\":{" + payloadMembers
                + "},\"target\":" + jsonValue(target) + "}";
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(canonical.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(64);
            for (byte value : digest) hex.append(String.format("%02x", value));
            return hex.toString();
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException("SHA-256 is unavailable", impossible);
        }
    }

    private String jsonValue(String value) {
        if (value == null) return "null";
        StringBuilder result = new StringBuilder(value.length() + 2).append('"');
        for (int index = 0; index < value.length(); index++) {
            char character = value.charAt(index);
            switch (character) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (character < 0x20) result.append(String.format("\\u%04x", (int) character));
                    else result.append(character);
                }
            }
        }
        return result.append('"').toString();
    }

    public record CvChangeStart(String kind, UUID id, boolean replay) {
    }

    public record CvChangeReview(String status, int applicationVersion, int requestVersion) {
    }
}
