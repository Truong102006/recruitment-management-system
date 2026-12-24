import { apiClient } from '../../../lib/http/api-client';
import {
  isDevBrowser,
  devMockStore,
  type AdminUserDto,
  type AuditLogItem,
  type OutboxEventItem,
} from '../../../lib/mocks/dev-mock-store';
import type {
  CompanyDto,
  JobDetailDto,
  AdminJobListItemDto,
  ReviewCompanyRequest,
  SuspendCompanyRequest,
  UnsuspendCompanyRequest,
  RecoverOwnerRequest,
  EligibleOwnerDto,
  AdminUpdateUserStatusRequest,
  AdminCloseJobRequest,
  AuditLogDto,
} from '@rms/contracts/public';

export interface AdminListParams {
  page?: number;
  limit?: number;
  status?: string;
  q?: string;
}

async function readAdminPage<T>(
  endpoint: string,
  params: AdminListParams | undefined,
  searchable: (item: T) => Array<string | null | undefined>,
) {
  type Response = { items: T[]; total: number; page: number; limit: number };
  const query = params?.q?.trim().toLocaleLowerCase() ?? '';
  const serverParams = { ...params };
  delete serverParams.q;
  const fetchPage = (pageParams: Omit<AdminListParams, 'q'>) =>
    apiClient.get<Response>(endpoint, { params: pageParams });
  if (!query) {
    const page = await fetchPage(serverParams);
    return { data: page.items, meta: { total: page.total } };
  }
  // The current admin API has no search parameter. Read every server page before
  // filtering so the displayed result is not limited to the first page.
  const first = await fetchPage({ ...serverParams, page: 1, limit: 50 });
  const items = [...first.items];
  for (let page = 2; page <= Math.ceil(first.total / 50); page++) {
    items.push(...(await fetchPage({ ...serverParams, page, limit: 50 })).items);
  }
  const matching = items.filter((item) =>
    searchable(item).some((value) => value?.toLocaleLowerCase().includes(query)),
  );
  const limit = params?.limit ?? 20;
  const offset = ((params?.page ?? 1) - 1) * limit;
  return { data: matching.slice(offset, offset + limit), meta: { total: matching.length } };
}

type AdminUserRecord = Pick<AdminUserDto, 'email' | 'fullName' | 'status' | 'version'> & {
  id: string;
  roles: Array<string | { role: string }>;
};

export const adminApi = {
  // Companies Management (UI26)
  getCompanies: async (
    params?: AdminListParams,
  ): Promise<{ data: CompanyDto[]; meta: { total: number } }> => {
    try {
      return await readAdminPage<CompanyDto>('/admin/companies', params, (item) => [
        item.name,
        item.taxCode,
      ]);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getAdminCompanies(params);
      }
      throw err;
    }
  },

  reviewCompany: async (companyId: string, payload: ReviewCompanyRequest): Promise<CompanyDto> => {
    try {
      return await apiClient.patch<CompanyDto>(`/admin/companies/${companyId}`, payload);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.reviewCompany(companyId, payload);
      }
      throw err;
    }
  },

  suspendCompany: async (
    companyId: string,
    payload: SuspendCompanyRequest,
  ): Promise<CompanyDto> => {
    try {
      return await apiClient.patch<CompanyDto>(`/admin/companies/${companyId}`, {
        ...payload,
        status: 'SUSPENDED',
      });
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.suspendCompany(companyId, payload);
      }
      throw err;
    }
  },

  unsuspendCompany: async (
    companyId: string,
    payload: UnsuspendCompanyRequest & { reason: string },
  ): Promise<CompanyDto> => {
    try {
      return await apiClient.patch<CompanyDto>(`/admin/companies/${companyId}`, {
        ...payload,
        status: 'APPROVED',
      });
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.unsuspendCompany(companyId, payload);
      }
      throw err;
    }
  },

  getEligibleOwners: async (companyId: string): Promise<EligibleOwnerDto[]> => {
    try {
      return await apiClient.get<EligibleOwnerDto[]>(
        `/admin/companies/${companyId}/eligible-owners`,
      );
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getEligibleOwners(companyId);
      }
      throw err;
    }
  },

  recoverOwner: async (companyId: string, payload: RecoverOwnerRequest): Promise<CompanyDto> => {
    try {
      return await apiClient.post<CompanyDto>(
        `/admin/companies/${companyId}/recover-owner`,
        payload,
      );
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.recoverOwner(companyId, payload);
      }
      throw err;
    }
  },

  // Users Management (UI27)
  getUsers: async (
    params?: AdminListParams,
  ): Promise<{ data: AdminUserDto[]; meta: { total: number } }> => {
    try {
      const page = await readAdminPage<AdminUserRecord>('/admin/users', params, (item) => [
        item.fullName,
        item.email,
      ]);
      return {
        ...page,
        data: page.data.map((user) => ({
          userId: user.id,
          email: user.email,
          fullName: user.fullName,
          status: user.status,
          version: user.version,
          role:
            ['ADMIN', 'RECRUITER', 'INTERVIEWER', 'CANDIDATE'].find((role) =>
              user.roles.some((r) => (typeof r === 'string' ? r : r.role) === role),
            ) ?? '',
        })),
      };
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getAdminUsers(params);
      }
      throw err;
    }
  },

  updateUserStatus: async (
    userId: string,
    payload: AdminUpdateUserStatusRequest,
  ): Promise<AdminUserDto> => {
    try {
      return await apiClient.patch<AdminUserDto>(`/admin/users/${userId}`, payload);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.updateUserStatus(userId, payload);
      }
      throw err;
    }
  },

  // Jobs Moderation (UI27)
  getJobs: async (
    params?: AdminListParams,
  ): Promise<{ data: AdminJobListItemDto[]; meta: { total: number } }> => {
    try {
      return await readAdminPage<AdminJobListItemDto>('/admin/jobs', params, (item) => [
        item.title,
        item.companyName,
      ]);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getAdminJobs(params);
      }
      throw err;
    }
  },

  closeJob: async (jobId: string, payload: AdminCloseJobRequest): Promise<JobDetailDto> => {
    try {
      return await apiClient.post<JobDetailDto>(`/admin/jobs/${jobId}/close`, payload);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.adminCloseJob(jobId, payload);
      }
      throw err;
    }
  },

  // Audit Logs (UI28)
  getAuditLogs: async (params?: {
    entityType?: string;
    q?: string;
  }): Promise<{ data: AuditLogItem[]; meta: { total: number } }> => {
    try {
      type AuditPage = { data: AuditLogDto[]; meta: { total: number } };
      const fetchPage = (page: number) =>
        apiClient.get<AuditPage>('/admin/audit', {
          params: { page, pageSize: 50 },
        });
      const first = await fetchPage(1);
      const logs = [...first.data];
      for (let page = 2; page <= Math.ceil(first.meta.total / 50); page++) {
        logs.push(...(await fetchPage(page)).data);
      }
      const q = params?.q?.trim().toLocaleLowerCase() ?? '';
      const resourceTypes: Record<string, string> = {
        companies: 'COMPANY',
        users: 'USER',
        jobs: 'JOB',
        interviews: 'INTERVIEW',
      };
      const normalized = logs.map((log) => {
        const lowerType = log.entityType.toLowerCase();
        const mappedType =
          resourceTypes[lowerType] ??
          (log.entityType === 'RESOURCE'
            ? (resourceTypes[log.action.split('.')[0] ?? ''] ?? log.entityType)
            : log.entityType);
        return {
          ...log,
          entityType: mappedType,
        };
      });
      const matching = normalized.filter(
        (log) =>
          (!params?.entityType || log.entityType === params.entityType) &&
          [log.action, log.entityType, log.entityId, log.actorId, log.reason, log.traceId].some(
            (value) => value?.toLocaleLowerCase().includes(q),
          ),
      );
      return {
        data: matching.map((log) => ({
          ...log,
          actorId: log.actorId ?? '',
          actorEmail: '',
          details: log.reason ?? '',
        })),
        meta: { total: matching.length },
      };
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getAuditLogs(params);
      }
      throw err;
    }
  },

  // Outbox Events & Retry (UI28)
  getOutboxEvents: async (params?: {
    status?: string;
  }): Promise<{ data: OutboxEventItem[]; meta: { total: number } }> => {
    try {
      return await apiClient.get<{ data: OutboxEventItem[]; meta: { total: number } }>(
        '/admin/events',
        {
          params: params as Record<string, string | number | boolean | undefined>,
        },
      );
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.getOutboxEvents(params);
      }
      throw err;
    }
  },

  retryOutboxEvent: async (eventId: string): Promise<OutboxEventItem> => {
    try {
      return await apiClient.post<OutboxEventItem>(`/admin/events/${eventId}/retry`);
    } catch (err) {
      if (isDevBrowser()) {
        return devMockStore.retryOutboxEvent(eventId);
      }
      throw err;
    }
  },
};
