package vn.rms.api.company;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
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
@RequestMapping("/api/companies")
public class CompaniesController {
    private final CompanyApplicationService companies;

    public CompaniesController(CompanyApplicationService companies) {
        this.companies = companies;
    }

    @GetMapping
    public ApiEnvelope<List<MyCompanyMembershipResponse>> listMyCompanies(HttpServletRequest request) {
        return new ApiEnvelope<>(companies.listMyCompanies(session(request)));
    }

    @PostMapping
    public ResponseEntity<ApiEnvelope<CompanyResponse>> createCompany(
            HttpServletRequest servletRequest, @RequestBody CreateCompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiEnvelope<>(companies.createCompany(session(servletRequest), request)));
    }

    @GetMapping("/{id}")
    public ApiEnvelope<CompanyResponse> getCompanyDetail(
            HttpServletRequest request, @PathVariable String id) {
        return new ApiEnvelope<>(companies.getCompanyDetail(session(request), id));
    }

    @PatchMapping("/{id}")
    public ApiEnvelope<CompanyResponse> updateCompany(
            HttpServletRequest servletRequest, @PathVariable String id,
            @RequestBody UpdateCompanyRequest request) {
        return new ApiEnvelope<>(companies.updateCompany(session(servletRequest), id, request));
    }

    @PostMapping("/{id}/resubmit")
    public ApiEnvelope<CompanyResponse> resubmitCompany(
            HttpServletRequest servletRequest, @PathVariable String id,
            @RequestBody ResubmitCompanyRequest request) {
        return new ApiEnvelope<>(companies.resubmitCompany(session(servletRequest), id, request));
    }

    private SessionAuthContext session(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context)) {
            throw new CompanyException(401, "UNAUTHORIZED", "Session cookie required");
        }
        return context;
    }
}
