package vn.rms.api.jobs;

import java.time.Instant;
import java.util.Set;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import jakarta.servlet.http.HttpServletRequest;
import vn.rms.api.common.ApiEnvelope;
import vn.rms.core.jobs.JobPage;
import vn.rms.core.jobs.JobPost;

@RestController
@RequestMapping("/api/companies/{id}/jobs")
public class CompanyJobsController {
    private final JobWorkflowService workflowService;

    public CompanyJobsController(JobWorkflowService workflowService) {
        this.workflowService = workflowService;
    }

    @GetMapping
    public JobPageResponse<JobResponse.Summary> listCompanyJobs(HttpServletRequest httpRequest,
            @PathVariable String id, @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer pageSize) {
        java.util.UUID actorId = JobControllerSupport.actorId(httpRequest);
        workflowService.validateQueryParameters(httpRequest.getParameterMap().keySet(), Set.of("page", "pageSize"));
        JobPage<JobPost> result = workflowService.getCompanyJobs(actorId, JobControllerSupport.uuidV4(id, "id"), page, pageSize);
        Instant now = Instant.now();
        return new JobPageResponse<>(result.data().stream().map(job -> JobResponse.summary(job, now)).toList(),
                new JobPageResponse.Meta(result.meta().page(), result.meta().pageSize(), result.meta().total(), result.meta().totalPages()));
    }

    @GetMapping("/{jobId}")
    public ApiEnvelope<JobResponse.Detail> getCompanyJob(HttpServletRequest httpRequest, @PathVariable String id,
            @PathVariable String jobId) {
        JobPost job = workflowService.getCompanyJob(JobControllerSupport.actorId(httpRequest),
                JobControllerSupport.uuidV4(id, "id"), JobControllerSupport.uuidV4(jobId, "jobId"));
        return new ApiEnvelope<>(JobResponse.detail(job, Instant.now()));
    }
}
