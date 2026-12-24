package vn.rms.api.application;

import jakarta.servlet.http.HttpServletRequest;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.rms.api.common.ApiError;
import vn.rms.core.application.ApplicationException;

@RestControllerAdvice(assignableTypes = ApplicationController.class)
public class ApplicationExceptionHandler {
    @ExceptionHandler(ApplicationException.class)
    ResponseEntity<ApiError> applicationError(ApplicationException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.status(exception.status()).header("X-Trace-Id", traceId)
                .body(new ApiError(exception.code(), exception.getMessage(), traceId, null));
    }

    private String traceId(HttpServletRequest request) {
        try {
            return UUID.fromString(request.getHeader("X-Trace-Id")).toString();
        } catch (RuntimeException ignored) {
            return UUID.randomUUID().toString();
        }
    }
}
