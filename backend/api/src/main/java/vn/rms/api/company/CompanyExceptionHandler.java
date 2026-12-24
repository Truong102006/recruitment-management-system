package vn.rms.api.company;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.rms.api.common.ApiError;
import vn.rms.core.company.CompanyException;

@RestControllerAdvice(assignableTypes = {CompaniesController.class, MembershipsController.class})
public class CompanyExceptionHandler {
    @ExceptionHandler(CompanyException.class)
    ResponseEntity<ApiError> companyError(CompanyException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.status(exception.status())
                .header("X-Trace-Id", traceId)
                .body(new ApiError(exception.code(), exception.getMessage(), traceId, exception.fieldErrors()));
    }

    private String traceId(HttpServletRequest request) {
        String supplied = request.getHeader("X-Trace-Id");
        if (supplied != null) {
            try {
                return UUID.fromString(supplied).toString();
            } catch (IllegalArgumentException ignored) {
                // Replace invalid caller-supplied trace identifiers.
            }
        }
        return UUID.randomUUID().toString();
    }
}
