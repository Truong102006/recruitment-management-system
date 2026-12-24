package vn.rms.api.jobs;

import java.util.UUID;
import jakarta.servlet.http.HttpServletRequest;
import vn.rms.api.identity.SessionAuthenticationFilter;
import vn.rms.core.identity.SessionAuthContext;
import vn.rms.core.jobs.JobException;

final class JobControllerSupport {
    private JobControllerSupport() {
    }

    static UUID actorId(HttpServletRequest request) {
        Object value = request.getAttribute(SessionAuthenticationFilter.SESSION_CONTEXT_ATTRIBUTE);
        if (!(value instanceof SessionAuthContext context)) {
            throw new JobException(401, "UNAUTHORIZED", "Authentication required");
        }
        return context.session().userId();
    }

    static UUID uuidV4(String value, String field) {
        try {
            UUID uuid = UUID.fromString(value);
            if (uuid.version() != 4) throw new IllegalArgumentException();
            return uuid;
        } catch (RuntimeException exception) {
            throw JobException.validation("Validation failed", field, field + " must be a UUID version 4");
        }
    }
}
