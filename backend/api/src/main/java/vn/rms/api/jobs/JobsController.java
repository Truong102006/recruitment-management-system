package vn.rms.api.jobs;

import java.time.Instant;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.core.jobs.JobPage;
import vn.rms.core.jobs.JobPost;

@RestController
@RequestMapping("/api/jobs")
public class JobsController {
    private final JobWorkflowService workflowService;

    public JobsController(JobWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public JobPageResponse<JobResponse.Summary> searchPublicJobs(HttpServletRequest httpRequest, JobSearchRequest query) {
        workflowService.validateQueryParameters(httpRequest.getParameterMap().keySet(), Set.of(
                "page", "pageSize", "q", "location", "jobType", "workplaceMode", "skillIds", "skillMatchMode",
                "salaryMin", "salaryMax", "currency", "sortBy", "sortOrder"));
        JobPage<JobPost> page = workflowService.searchPublicJobs(query);
        Instant now = Instant.now();
        return new JobPageResponse<>(page.data().stream().map(job -> JobResponse.summary(job, now)).toList(),
                new JobPageResponse.Meta(page.meta().page(), page.meta().pageSize(), page.meta().total(), page.meta().totalPages()));
    }

    @GetMapping("/{id}")
    public ApiEnvelope<JobResponse.Detail> getPublicJob(@PathVariable String id) {
        JobPost job = workflowService.getPublicJob(JobControllerSupport.uuidV4(id, "id"));
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiEnvelope<JobResponse.Detail> createDraft(HttpServletRequest httpRequest, @RequestBody JobMutationRequest request) {
        JobPost job = workflowService.createDraft(JobControllerSupport.actorId(httpRequest), request);
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }

    @PatchMapping("/{id}")
    public ApiEnvelope<JobResponse.Detail> updateJob(HttpServletRequest httpRequest, @PathVariable String id,
            @RequestBody JobMutationRequest request) {
        JobPost job = workflowService.updateJob(JobControllerSupport.actorId(httpRequest),
                JobControllerSupport.uuidV4(id, "id"), request);
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }

    @PostMapping("/{id}/publish")
    public ApiEnvelope<JobResponse.Detail> publishJob(HttpServletRequest httpRequest, @PathVariable String id,
            @RequestBody JobMutationRequest request) {
        JobPost job = workflowService.publishJob(JobControllerSupport.actorId(httpRequest),
                JobControllerSupport.uuidV4(id, "id"), request);
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }

    @PostMapping("/{id}/close")
    public ApiEnvelope<JobResponse.Detail> closeJob(HttpServletRequest httpRequest, @PathVariable String id,
            @RequestBody JobMutationRequest request) {
        JobPost job = workflowService.closeJob(JobControllerSupport.actorId(httpRequest),
                JobControllerSupport.uuidV4(id, "id"), request);
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }
}
