import { apiClient } from '../../../lib/http/api-client';

export interface CohortStage {
  status: string;
  count: number;
  rate: number | null;
}

interface CohortResponse {
  asOf: string;
  publishedJobs: number;
  denominator: number;
  stages: CohortStage[];
}

export interface RecruitmentFunnel {
  submitted: number;
  screening: number;
  interviewed: number;
  hired: number;
  rejected: number;
  asOf: string;
  publishedJobs?: number;
  stages?: CohortStage[];
  rates: { overallHiredRate: number | null };
}

export const statisticsApi = {
  async getRecruitmentFunnel(
    companyId: string | undefined,
    range: { from: string; to: string },
    signal?: AbortSignal,
  ): Promise<RecruitmentFunnel> {
    const report = await apiClient.get<CohortResponse>('/statistics', {
      params: { ...(companyId ? { companyId } : {}), ...range },
      signal,
    });
    const stages = new Map(report.stages.map((stage) => [stage.status, stage]));
    return {
      submitted: report.denominator,
      screening: stages.get('SCREENING')?.count ?? 0,
      interviewed: stages.get('INTERVIEWED')?.count ?? 0,
      hired: stages.get('HIRED')?.count ?? 0,
      rejected: stages.get('REJECTED')?.count ?? 0,
      publishedJobs: report.publishedJobs,
      stages: report.stages,
      asOf: report.asOf,
      rates: { overallHiredRate: stages.get('HIRED')?.rate ?? null },
    };
  },
};
