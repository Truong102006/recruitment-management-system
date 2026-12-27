import { apiClient, ApiException } from '../../../lib/http/api-client';
import type {
  CandidateApplicationDto,
  CandidateHistoryDto,
  ApplicationStatus,
  ReviewApplicationRequest,
  ReviewCvChangeRequest,
  PublishResultRequest,
} from '@rms/contracts/public';

export interface PendingCvChange {
  requestId: string;
  requestVersion: number;
  newCvId: string;
  newCvName?: string;
  reason?: string;
  createdAt: string;
}

export interface RecruiterApplicationItem extends CandidateApplicationDto {
  jobTitle: string;
  pendingCvChange?: PendingCvChange | null;
}

export interface CompanyApplicationsQuery {
  jobId?: string;
  status?: ApplicationStatus;
  q?: string;
  page?: number;
  pageSize?: number;
}

export interface CompanyApplicationsResponse {
  data: RecruiterApplicationItem[];
  meta: {
    page?: number;
    pageSize?: number;
    total: number;
  };
}

export interface RejectCvChangePayload extends ReviewCvChangeRequest {
  reason: string;
}

const companyScopeByApp = new Map<string, string>();
const pendingRequestByApp = new Map<string, string>();

function normalizeApplication(
  item: CandidateApplicationDto &
    Partial<Pick<RecruiterApplicationItem, 'jobTitle' | 'pendingCvChange'>>,
): RecruiterApplicationItem {
  return {
    ...item,
    jobTitle: item.jobTitle ?? '',
  };
}

export const applicationsApi = {
  getCompanyApplications: async (
    companyId: string,
    params?: CompanyApplicationsQuery,
  ): Promise<CompanyApplicationsResponse> => {
    const response = await apiClient.get<{
      data: Array<CandidateApplicationDto & { jobTitle?: string }>;
      meta: { page?: number; pageSize?: number; total: number };
    }>('/api/applications', {
      params: {
        companyId,
        ...(params as Record<string, string | number | boolean | undefined>),
      },
    });
    return {
      data: response.data.map(normalizeApplication),
      meta: response.meta,
    };
  },

  getApplicationDetail: async (
    applicationId: string,
    companyId?: string,
  ): Promise<RecruiterApplicationItem> => {
    if (companyId) {
      companyScopeByApp.set(applicationId, companyId);
    }
    const item = await apiClient.get<CandidateApplicationDto & { jobTitle?: string }>(
      `/api/applications/${encodeURIComponent(applicationId)}`,
      { params: companyId ? { companyId } : undefined },
    );
    return normalizeApplication(item);
  },

  getApplicationHistory: async (
    applicationId: string,
    companyId?: string,
  ): Promise<CandidateHistoryDto[]> => {
    return apiClient.get<CandidateHistoryDto[]>(
      `/api/applications/${encodeURIComponent(applicationId)}/history`,
      { params: companyId ? { companyId } : undefined },
    );
  },

  getPendingCvChange: async (
    applicationId: string,
    companyId?: string,
  ): Promise<PendingCvChange | null> => {
    if (companyId) {
      companyScopeByApp.set(applicationId, companyId);
    }
    const pending = await apiClient.get<PendingCvChange | null>(
      `/api/applications/${encodeURIComponent(applicationId)}/cv-change/pending`,
      { params: companyId ? { companyId } : undefined },
    );
    if (pending) {
      pendingRequestByApp.set(applicationId, pending.requestId);
    } else {
      pendingRequestByApp.delete(applicationId);
    }
    return pending ?? null;
  },

  reviewApplication: async (
    applicationId: string,
    payload: ReviewApplicationRequest,
  ): Promise<CandidateApplicationDto> => {
    return apiClient.post<CandidateApplicationDto>(
      `/api/applications/${encodeURIComponent(applicationId)}/review`,
      payload,
    );
  },

  /**
   * Approves the pending CV change request for an application via canonical
   * `POST /api/cv-change/:requestId/approve`, preserving the 2-argument signature
   * expected by shared FE2 flow callers.
   */
  reviewCvChange: async (
    applicationId: string,
    payload: ReviewCvChangeRequest,
  ): Promise<CandidateApplicationDto> => {
    let requestId = pendingRequestByApp.get(applicationId);
    if (!requestId) {
      const companyId = companyScopeByApp.get(applicationId);
      const pending = await applicationsApi.getPendingCvChange(applicationId, companyId);
      requestId = pending?.requestId;
    }
    if (!requestId) {
      throw new ApiException(409, {
        code: 'STATE_CONFLICT',
        message: 'Không tìm thấy đề nghị thay đổi CV đang chờ duyệt.',
      });
    }
    const result = await apiClient.post<CandidateApplicationDto>(
      `/api/cv-change/${encodeURIComponent(requestId)}/approve`,
      payload,
    );
    pendingRequestByApp.delete(applicationId);
    return result;
  },

  rejectCvChange: async (
    requestId: string,
    payload: RejectCvChangePayload,
    applicationId?: string,
  ): Promise<CandidateApplicationDto> => {
    const result = await apiClient.post<CandidateApplicationDto>(
      `/api/cv-change/${encodeURIComponent(requestId)}/reject`,
      payload,
    );
    if (applicationId) {
      pendingRequestByApp.delete(applicationId);
    }
    return result;
  },

  previewResult: (applicationId: string, payload: PublishResultRequest) =>
    apiClient.post<{ publicMessage: string }>(
      `/api/applications/${encodeURIComponent(applicationId)}/result/preview`,
      {
        version: payload.version,
        result: payload.result,
        publicMessage: payload.message,
        internalReason: payload.reason,
      },
    ),

  publishResult: async (
    applicationId: string,
    payload: PublishResultRequest,
  ): Promise<CandidateApplicationDto> => {
    return apiClient.post<CandidateApplicationDto>(
      `/api/applications/${encodeURIComponent(applicationId)}/publish-result`,
      payload,
    );
  },
};
