package vn.rms.api.application;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.UUID;
import vn.rms.core.application.ApplicationModels.PendingCvChange;

public record PendingCvChangeResponse(UUID requestId, int requestVersion, UUID newCvId,
        @JsonInclude(JsonInclude.Include.NON_NULL) String newCvName, Instant createdAt) {
    public static PendingCvChangeResponse from(PendingCvChange value) {
        return value == null ? null : new PendingCvChangeResponse(value.requestId(), value.requestVersion(),
                value.newCvId(), value.newCvName(), value.createdAt());
    }
}
