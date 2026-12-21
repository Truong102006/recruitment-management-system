package vn.rms.api.common;

import java.util.List;
import java.util.Map;

public record ApiError(String code, String message, String traceId, Map<String, List<String>> fieldErrors) {
}
