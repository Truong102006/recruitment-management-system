package vn.rms.api.common;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import jakarta.servlet.http.HttpServletRequest;
import vn.rms.core.identity.IdentityAuthException;

@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(IdentityAuthException.class)
    ResponseEntity<ApiError> identityError(IdentityAuthException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.status(exception.status())
                .header("X-Trace-Id", traceId)
                .body(new ApiError(exception.code(), exception.getMessage(), traceId, null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<ApiError> validationError(MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, List<String>> fields = new LinkedHashMap<>();
        exception.getBindingResult().getFieldErrors().forEach(error ->
                fields.computeIfAbsent(error.getField(), ignored -> new ArrayList<>())
                        .add(error.getDefaultMessage() == null ? "Invalid value" : error.getDefaultMessage()));
        String traceId = traceId(request);
        return ResponseEntity.badRequest()
                .header("X-Trace-Id", traceId)
                .body(new ApiError("VALIDATION_FAILED", "Validation failed", traceId, fields));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    ResponseEntity<ApiError> unreadableBody(HttpMessageNotReadableException exception, HttpServletRequest request) {
        String traceId = traceId(request);
        return ResponseEntity.badRequest()
                .header("X-Trace-Id", traceId)
                .body(new ApiError("VALIDATION_FAILED", "Request body is invalid", traceId, null));
    }

    private String traceId(HttpServletRequest request) {
        String supplied = request.getHeader("X-Trace-Id");
        if (supplied != null) {
            try {
                return UUID.fromString(supplied).toString();
            } catch (IllegalArgumentException ignored) {
                // Invalid external trace identifiers are replaced.
            }
        }
        return UUID.randomUUID().toString();
    }
}
