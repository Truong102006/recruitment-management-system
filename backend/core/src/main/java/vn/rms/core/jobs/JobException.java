package vn.rms.core.jobs;

import java.util.List;
import java.util.Map;

public final class JobException extends RuntimeException {
    private final int status;
    private final String code;
    private final Map<String, List<String>> fieldErrors;

    public JobException(int status, String code, String message) {
        this(status, code, message, null);
    }

    public JobException(int status, String code, String message, Map<String, List<String>> fieldErrors) {
        super(message);
        this.status = status;
        this.code = code;
        this.fieldErrors = fieldErrors;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }

    public Map<String, List<String>> fieldErrors() {
        return fieldErrors;
    }

    public static JobException validation(String message, String field, String fieldMessage) {
        return new JobException(400, "VALIDATION_FAILED", message, Map.of(field, List.of(fieldMessage)));
    }

    public static JobException notFound(String message) {
        return new JobException(404, "NOT_FOUND", message);
    }

    public static JobException forbidden(String message) {
        return new JobException(403, "FORBIDDEN", message);
    }

    public static JobException conflict(String message) {
        return new JobException(409, "CONFLICT", message);
    }
}
