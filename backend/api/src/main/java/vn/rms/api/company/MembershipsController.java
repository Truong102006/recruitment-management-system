package vn.rms.api.company;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.company.CompanyException;
import vn.rms.core.identity.SessionAuthContext;

@RestController
@RequestMapping("/api/companies/{id}")
public class MembershipsController {
    private final CompanyApplicationService companies;

    public MembershipsController(CompanyApplicationService companies) {
        this.companies = companies;
    }

    @GetMapping("/members")
    public ApiEnvelope<List<CompanyMemberResponse>> listMembers(
            HttpServletRequest request, @PathVariable String id) {
        return new ApiEnvelope<>(companies.listMembers(session(request), id));
    }

    @PostMapping("/members")
    public ResponseEntity<ApiEnvelope<CompanyMemberResponse>> addMember(
            HttpServletRequest servletRequest, @PathVariable String id, @RequestBody AddMemberRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiEnvelope<>(companies.addMember(session(servletRequest), id, request)));
    }

    @PatchMapping("/members/{userId}")
    public ApiEnvelope<CompanyMemberResponse> updateMember(
            HttpServletRequest request, @PathVariable String id, @PathVariable String userId,
            @RequestBody UpdateMemberRequest body) {
        return new ApiEnvelope<>(companies.updateMember(session(request), id, userId, body));
    }

    @PostMapping("/transfer-owner")
    public ApiEnvelope<Map<String, Boolean>> transferOwner(
            HttpServletRequest request, @PathVariable String id, @RequestBody TransferOwnerRequest body) {
        companies.transferOwner(session(request), id, body);
        return new ApiEnvelope<>(Map.of("success", true));
    }

    private SessionAuthContext session(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context)) {
            throw new CompanyException(401, "UNAUTHORIZED", "Session cookie required");
        }
        return context;
    }
}
