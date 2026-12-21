package vn.rms.api.jobs;

import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;
import vn.rms.api.common.ApiError;
import vn.rms.core.jobs.JobException;

@RestControllerAdvice(assignableTypes = {JobsController.class, CompanyJobsController.class})
public class JobExceptionHandler {
    @ExceptionHandler(JobException.class)
    ResponseEntity<ApiError> jobError(JobException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.status(exception.status()).header("X-Trace-Id", traceId)
                .body(new ApiError(exception.code(), exception.getMessage(), traceId, exception.fieldErrors()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> invalidIdentifier(IllegalArgumentException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.badRequest().header("X-Trace-Id", traceId)
                .body(new ApiError("VALIDATION_FAILED", "Validation failed", traceId,
                        java.util.Map.of("id", java.util.List.of("must be a UUID version 4"))));
    }

    private String traceId(HttpServletRequest request) {
        try {
            return UUID.fromString(request.getHeader("X-Trace-Id")).toString();
        } catch (RuntimeException ignored) {
            return UUID.randomUUID().toString();
        }
    }
}
