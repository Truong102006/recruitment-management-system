package vn.rms.api.interview;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.rms.api.common.ApiError;
import vn.rms.core.application.ApplicationException;

@RestControllerAdvice(assignableTypes = InterviewReadController.class)
public class InterviewExceptionHandler {
    @ExceptionHandler(ApplicationException.class)
    ResponseEntity<ApiError> handle(ApplicationException failure, HttpServletRequest request) {
        String traceId;
        try { traceId = UUID.fromString(request.getHeader("X-Trace-Id")).toString(); }
        catch (RuntimeException invalid) { traceId = UUID.randomUUID().toString(); }
        return ResponseEntity.status(failure.status()).header("X-Trace-Id", traceId)
                .body(new ApiError(failure.code(), failure.getMessage(), traceId, null));
    }
}
