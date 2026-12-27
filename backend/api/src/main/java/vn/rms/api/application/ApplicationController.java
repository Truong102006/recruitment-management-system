package vn.rms.api.application;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.application.ApplicationException;
import vn.rms.core.application.ApplicationModels.ApplicationView;
import vn.rms.core.application.ApplicationModels.HistoryView;
import vn.rms.core.identity.SessionAuthContext;

@RestController
public class ApplicationController {
    private final ApplicationService applications;

    public ApplicationController(ApplicationService applications) {
        this.applications = applications;
    }

    @GetMapping("/api/applications")
    public Object list(
            HttpServletRequest request,
            @RequestParam(required = false) String companyId,
            @RequestParam(required = false) String jobId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "1") String page,
            @RequestParam(defaultValue = "20") String pageSize) {
        return applications.list(actor(request), companyId, jobId, status, q,
                integer(page, "page"), integer(pageSize, "pageSize"));
    }

    @GetMapping("/api/applications/{id}")
    public ApiEnvelope<ApplicationView> one(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestParam(required = false) String companyId) {
        return new ApiEnvelope<>(applications.one(actor(request), id, companyId));
    }

    @GetMapping("/api/applications/{id}/history")
    public ApiEnvelope<List<HistoryView>> history(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestParam(required = false) String companyId) {
        return new ApiEnvelope<>(applications.history(actor(request), id, companyId));
    }

    @GetMapping("/api/applications/{id}/cv-change/pending")
    public Object pendingCvChange(
            HttpServletRequest request,
            @PathVariable String id,
            @RequestParam(required = false) String companyId) {
        PendingCvChangeResponse pending = PendingCvChangeResponse.from(
                applications.pendingCvChange(actor(request), id, companyId));
        return pending == null ? null : new ApiEnvelope<>(pending);
    }

    @PostMapping("/api/jobs/{id}/applications")
    public ResponseEntity<ApiEnvelope<ApplicationView>> submit(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody SubmitApplicationRequest body) {
        ApplicationView created = applications.submit(actor(request), id, body.cvId(), body.coverLetter(),
                request.getHeader("Idempotency-Key"));
        return ResponseEntity.status(HttpStatus.CREATED).body(new ApiEnvelope<>(created));
    }

    @PostMapping("/api/applications/{id}/cv-change")
    public ApiEnvelope<ApplicationService.CvChangeStart> requestCvChange(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody ChangeCvRequest body) {
        return new ApiEnvelope<>(applications.requestCvChange(actor(request), id, body.newCvId(), body.version(),
                request.getHeader("Idempotency-Key")));
    }

    @PostMapping("/api/cv-change/{id}/approve")
    public ApiEnvelope<ApplicationService.CvChangeReview> approveCvChange(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody ReviewCvChangeRequest body) {
        return new ApiEnvelope<>(applications.reviewCvChange(actor(request), id, body.applicationVersion(),
                body.requestVersion(), "APPROVE", body.reason()));
    }

    @PostMapping("/api/cv-change/{id}/reject")
    public ApiEnvelope<ApplicationService.CvChangeReview> rejectCvChange(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody ReviewCvChangeRequest body) {
        return new ApiEnvelope<>(applications.reviewCvChange(actor(request), id, body.applicationVersion(),
                body.requestVersion(), "REJECT", body.reason()));
    }

    @PostMapping("/api/applications/{id}/review")
    public ApiEnvelope<vn.rms.core.application.ApplicationModels.Mutation> review(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody ReviewApplicationRequest body) {
        return new ApiEnvelope<>(applications.review(actor(request), id, body.status(), body.version()));
    }

    @PostMapping("/api/applications/{id}/result/preview")
    public ApiEnvelope<ApplicationService.ResultPreview> preview(HttpServletRequest request,
            @PathVariable String id, @Valid @RequestBody ResultRequest body) {
        return new ApiEnvelope<>(applications.preview(actor(request), id, body));
    }

    @PostMapping("/api/applications/{id}/result")
    public ApiEnvelope<ApplicationView> publish(HttpServletRequest request,
            @PathVariable String id, @Valid @RequestBody ResultRequest body) {
        String key = request.getHeader("Idempotency-Key");
        vn.rms.core.application.ApplicationRules.validateIdempotencyKey(key);
        return new ApiEnvelope<>(applications.publish(actor(request), id, body, key));
    }

    @PostMapping("/api/applications/{id}/publish-result")
    public ApiEnvelope<ApplicationView> publishFromDialog(HttpServletRequest request,
            @PathVariable String id, @Valid @RequestBody ResultRequest.Dialog body) {
        return new ApiEnvelope<>(applications.publish(actor(request), id,
                new ResultRequest(body.result(), body.version(), body.message(), body.reason()),
                request.getHeader("Idempotency-Key")));
    }

    @PostMapping("/api/applications/{id}/withdraw")
    public ApiEnvelope<vn.rms.core.application.ApplicationModels.Mutation> withdraw(
            HttpServletRequest request,
            @PathVariable String id,
            @Valid @RequestBody VersionRequest body) {
        return new ApiEnvelope<>(applications.withdraw(actor(request), id, body.version()));
    }

    private UUID actor(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context) || context.session() == null) {
            throw new ApplicationException(401, "UNAUTHORIZED", "Session cookie required");
        }
        return context.session().userId();
    }

    private int integer(String value, String field) {
        try {
            return Integer.parseInt(value);
        } catch (RuntimeException invalid) {
            throw ApplicationException.validation(field + " must be an integer");
        }
    }
}
