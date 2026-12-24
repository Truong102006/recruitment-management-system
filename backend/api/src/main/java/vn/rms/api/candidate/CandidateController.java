package vn.rms.api.candidate;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.IdentityAuthException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
public class CandidateController {
    private final CandidateManagementService candidates;

    public CandidateController(CandidateManagementService candidates) {
        this.candidates = candidates;
    }

    @GetMapping("/api/candidate/profile")
    public ApiEnvelope<Map<String, Object>> getProfile(HttpServletRequest request) {
        return new ApiEnvelope<>(candidates.getProfile(session(request)));
    }

    @PatchMapping("/api/candidate/profile")
    public ApiEnvelope<Map<String, Object>> patchProfile(
            HttpServletRequest servletRequest, @Valid @RequestBody CandidateProfilePatchRequest request) {
        return new ApiEnvelope<>(candidates.patchProfile(session(servletRequest), request));
    }

    @GetMapping("/api/saved-jobs")
    public Map<String, Object> listSavedJobs(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return candidates.listSavedJobs(session(request), page, pageSize);
    }

    @PutMapping("/api/saved-jobs/{jobId}")
    public ResponseEntity<Void> saveJob(HttpServletRequest request, @PathVariable UUID jobId) {
        candidates.saveJob(session(request), jobId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/api/saved-jobs/{jobId}")
    public ResponseEntity<Void> removeSavedJob(HttpServletRequest request, @PathVariable UUID jobId) {
        candidates.removeSavedJob(session(request), jobId);
        return ResponseEntity.noContent().build();
    }

    private SessionAuthContext session(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context)) {
            throw new IdentityAuthException(401, "UNAUTHORIZED", "Session cookie required");
        }
        return context;
    }
}
