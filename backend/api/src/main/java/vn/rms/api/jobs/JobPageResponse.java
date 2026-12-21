package vn.rms.api.jobs;

import java.util.List;

public record JobPageResponse<T>(List<T> data, Meta meta) {
    public JobPageResponse {
        data = List.copyOf(data);
    }

    public record Meta(int page, int pageSize, long total, long totalPages) {
    }
}
