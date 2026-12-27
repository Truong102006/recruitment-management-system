package vn.rms.api.admin;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminManagementService service;

    public AdminController(AdminManagementService service) {
        this.service = service;
    }

    @GetMapping("users")
    public ApiEnvelope<Map<String, Object>> users(
            HttpServletRequest request, @Valid AdminRequests.ListQuery query) {
        return new ApiEnvelope<>(service.listUsers(actor(request), query));
    }

    @GetMapping("companies")
    public ApiEnvelope<Map<String, Object>> companies(
            HttpServletRequest request, @Valid AdminRequests.ListQuery query) {
        return new ApiEnvelope<>(service.listCompanies(actor(request), query));
    }

    @GetMapping("jobs")
    public ApiEnvelope<Map<String, Object>> jobs(
            HttpServletRequest request, @Valid AdminRequests.ListQuery query) {
        return new ApiEnvelope<>(service.listJobs(actor(request), query));
    }

    @GetMapping("companies/{id}")
    public ApiEnvelope<Map<String, Object>> company(HttpServletRequest request, @PathVariable UUID id) {
        return new ApiEnvelope<>(service.company(actor(request), id));
    }

    @GetMapping("companies/{id}/eligible-owners")
    public ApiEnvelope<?> eligibleOwners(HttpServletRequest request, @PathVariable UUID id) {
        return new ApiEnvelope<>(service.eligibleOwners(actor(request), id));
    }

    @PatchMapping("users/{id}")
    public ApiEnvelope<Map<String, Object>> decideUser(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AdminRequests.UserDecision decision) {
        return new ApiEnvelope<>(service.decideUser(actor(request), id, decision));
    }

    @PatchMapping("companies/{id}")
    public ApiEnvelope<Map<String, Object>> decideCompany(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AdminRequests.CompanyDecision decision) {
        return new ApiEnvelope<>(service.decideCompany(actor(request), id, decision));
    }

    @PostMapping("companies/{id}/recover-owner")
    public ApiEnvelope<Map<String, Object>> recoverOwner(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AdminRequests.RecoverOwner recovery) {
        return new ApiEnvelope<>(service.recoverOwner(actor(request), id, recovery));
    }

    @PostMapping("jobs/{id}/close")
    public ApiEnvelope<Map<String, Object>> closeJob(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AdminRequests.Mutation mutation) {
        return new ApiEnvelope<>(service.closeJob(actor(request), id, mutation));
    }

    @PostMapping("interviews/{id}/security-cancel")
    public ApiEnvelope<Map<String, Object>> securityCancelInterview(
            HttpServletRequest request,
            @PathVariable UUID id,
            @Valid @RequestBody AdminRequests.Mutation mutation) {
        return new ApiEnvelope<>(service.securityCancelInterview(actor(request), id, mutation));
    }

    private SessionAuthContext actor(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (value instanceof SessionAuthContext context) return context;
        throw AdminManagementService.unauthorized();
    }
}
