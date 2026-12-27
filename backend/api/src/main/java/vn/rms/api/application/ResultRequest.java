package vn.rms.api.application;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.text.Normalizer;
import vn.rms.core.application.ApplicationException;

public record ResultRequest(
        @NotNull @Pattern(regexp = "HIRED|REJECTED") String result,
        @NotNull @Min(0) Integer version, String publicMessage, String internalReason) {

    public record Dialog(
            @NotNull @Pattern(regexp = "HIRED|REJECTED") String result,
            @NotNull @Min(0) Integer version, String message, String reason) {}

    ResultRequest normalized() {
        String message = required(publicMessage);
        if (message.codePointCount(0, message.length()) > 3000) {
            throw ApplicationException.validation("Public message exceeds 3000 characters");
        }
        String reason = internalReason == null && "HIRED".equals(result) ? null : required(internalReason);
        return new ResultRequest(result, version, message, reason);
    }

    private static String required(String text) {
        if (text == null || text.isBlank() || text.indexOf(0) >= 0) {
            throw ApplicationException.validation("A public message and a reason for rejection are required");
        }
        return Normalizer.normalize(text.strip(), Normalizer.Form.NFC);
    }
}
