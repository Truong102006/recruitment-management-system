package vn.rms.core.company;

import java.util.List;
import java.util.Map;

public final class CompanyException extends RuntimeException {
    private final int status;
    private final String code;
    private final Map<String, List<String>> fieldErrors;

    public CompanyException(int status, String code, String message) {
        this(status, code, message, null);
    }

    public CompanyException(int status, String code, String message, Map<String, List<String>> fieldErrors) {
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
}
