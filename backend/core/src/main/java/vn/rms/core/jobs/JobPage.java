package vn.rms.core.jobs;

import java.util.List;

public record JobPage<T>(List<T> data, Meta meta) {
    public JobPage {
        data = List.copyOf(data);
    }

    public record Meta(int page, int pageSize, long total, long totalPages) {
    }
}
