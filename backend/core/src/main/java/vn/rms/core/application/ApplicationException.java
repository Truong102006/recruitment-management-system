package vn.rms.core.application;

public final class ApplicationException extends RuntimeException {
    private final int status;
    private final String code;

    public ApplicationException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }

    public static ApplicationException validation(String message) {
        return new ApplicationException(400, "VALIDATION_FAILED", message);
    }

    public static ApplicationException forbidden(String message) {
        return new ApplicationException(403, "ACTION_FORBIDDEN", message);
    }

    public static ApplicationException notFound(String message) {
        return new ApplicationException(404, "RESOURCE_NOT_FOUND", message);
    }

    public static ApplicationException conflict(String code, String message) {
        return new ApplicationException(409, code, message);
    }
}
