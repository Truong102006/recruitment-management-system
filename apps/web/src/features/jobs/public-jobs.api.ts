import { apiClient } from '../../lib/http/api-client';
import { normalizeJobSalary } from './salary-adapter';
import type {
  JobSearchQuery,
  JobSummaryDto,
  JobDetailDto,
  PageResponse,
  SkillDto,
  SavedJobDto,
} from '@rms/contracts/public';

export async function searchPublicJobs(
  query: JobSearchQuery = {},
): Promise<PageResponse<JobSummaryDto>> {
  const salaryMin = query.salaryMin !== undefined ? query.salaryMin : query.minSalary;
  const salaryMax = query.salaryMax !== undefined ? query.salaryMax : query.maxSalary;
  const sortBy = query.sortBy || 'createdAt';

  const params: Record<string, string | number | boolean | undefined> = {
    q: query.q || undefined,
    location: query.location || undefined,
    jobType: query.jobType || undefined,
    workplaceMode: query.workplaceMode || undefined,
    currency: query.currency || undefined,
    salaryMin: salaryMin !== undefined ? salaryMin : undefined,
    salaryMax: salaryMax !== undefined ? salaryMax : undefined,
    page: query.page || 1,
    pageSize: query.pageSize || 10,
    sortBy: sortBy,
    sortOrder: query.sortOrder || 'desc',
  };

  const response = await apiClient.get<PageResponse<JobSummaryDto>>('/api/jobs', { params });
  return { ...response, data: response.data.map(normalizeJobSalary) };
}

export async function getPublicJobDetail(id: string): Promise<JobDetailDto> {
  const job = await apiClient.get<JobDetailDto>(`/api/jobs/${encodeURIComponent(id)}`);
  return normalizeJobSalary(job);
}

export async function getActiveSkills(): Promise<SkillDto[]> {
  return apiClient.get<SkillDto[]>('/api/skills');
}

export async function saveJob(jobId: string): Promise<void> {
  return apiClient.put<void>(`/api/saved-jobs/${encodeURIComponent(jobId)}`);
}

export async function unsaveJob(jobId: string): Promise<void> {
  return apiClient.delete<void>(`/api/saved-jobs/${encodeURIComponent(jobId)}`);
}

export async function getSavedJobs(
  page: number = 1,
  pageSize: number = 50,
): Promise<PageResponse<SavedJobDto>> {
  return apiClient.get<PageResponse<SavedJobDto>>('/api/saved-jobs', {
    params: { page, pageSize },
  });
}
