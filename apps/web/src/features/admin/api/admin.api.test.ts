import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '../../../lib/http/api-client';
import { adminApi } from './admin.api';

afterEach(() => {
  vi.unstubAllGlobals();
});

describe('Admin API against backend response contracts', () => {
  it('maps audit reasons and filters records from the API', async () => {
    const get = vi.spyOn(apiClient, 'get').mockResolvedValueOnce({
      data: [
        {
          id: 'log-1',
          actorId: null,
          action: 'companies.suspend',
          entityType: 'RESOURCE',
          entityId: 'company-1',
          reason: 'Policy violation',
          traceId: 'trace-1',
          createdAt: '2026-01-01',
        },
      ],
      meta: { total: 1, page: 1, pageSize: 50 },
    });
    const result = await adminApi.getAuditLogs({ q: 'violation', entityType: 'COMPANY' });
    expect(result.data[0]?.details).toBe('Policy violation');
    expect(result.data[0]?.actorId).toBe('');
    expect(result.data[0]?.entityType).toBe('COMPANY');
    expect(result.meta.total).toBe(1);
    get.mockRestore();
  });
  it('searches across all server pages without sending the unsupported q parameter', async () => {
    const get = vi.spyOn(apiClient, 'get');
    get.mockResolvedValueOnce({
      items: Array.from({ length: 50 }, (_, id) => ({ name: `Other ${id}`, taxCode: `TAX-${id}` })),
      total: 51,
      page: 1,
      limit: 50,
    });
    get.mockResolvedValueOnce({
      items: [{ name: 'Target Company', taxCode: 'TARGET-001' }],
      total: 51,
      page: 2,
      limit: 50,
    });
    const result = await adminApi.getCompanies({ q: 'target', limit: 20 });
    expect(result.meta.total).toBe(1);
    expect(result.data[0]?.name).toBe('Target Company');
    expect(get).toHaveBeenCalledWith('/admin/companies', { params: { page: 1, limit: 50 } });
    expect(get).toHaveBeenCalledWith('/admin/companies', { params: { page: 2, limit: 50 } });
    get.mockRestore();
  });
  it('sends the required suspended status and audit reason', async () => {
    const patch = vi.spyOn(apiClient, 'patch').mockResolvedValueOnce({});
    await adminApi.suspendCompany('company-id', { version: 1, reason: 'Review' });
    expect(patch).toHaveBeenCalledWith('/admin/companies/company-id', {
      version: 1,
      reason: 'Review',
      status: 'SUSPENDED',
    });
    patch.mockRestore();
  });
  it('sends approval status and audit reason when lifting a suspension', async () => {
    const patch = vi.spyOn(apiClient, 'patch').mockResolvedValueOnce({});
    await adminApi.unsuspendCompany('company-id', { version: 2, reason: 'Review complete' });
    expect(patch).toHaveBeenCalledWith('/admin/companies/company-id', {
      version: 2,
      reason: 'Review complete',
      status: 'APPROVED',
    });
    patch.mockRestore();
  });
  it('maps the backend user list to real user IDs and preserves ADMIN in a multi-role account', async () => {
    apiClient.setBaseUrl('');
    vi.stubGlobal(
      'fetch',
      vi.fn().mockResolvedValue({
        ok: true,
        status: 200,
        headers: new Headers({ 'content-type': 'application/json' }),
        json: async () => ({
          data: {
            items: [
              {
                id: 'admin-id',
                email: 'admin@example.test',
                fullName: 'Administrator',
                status: 'ACTIVE',
                version: 2,
                roles: [{ role: 'CANDIDATE' }, { role: 'ADMIN' }],
              },
            ],
            total: 1,
            page: 1,
            limit: 20,
          },
        }),
      }),
    );
    const page = await adminApi.getUsers();
    expect(page).toEqual({
      data: [
        {
          userId: 'admin-id',
          email: 'admin@example.test',
          fullName: 'Administrator',
          status: 'ACTIVE',
          version: 2,
          role: 'ADMIN',
        },
      ],
      meta: { total: 1 },
    });
  });

  it.each(['getCompanies', 'getJobs'] as const)(
    'adapts %s from items/total without losing list data',
    async (method) => {
      const items = [{ id: 'resource-id' }];
      vi.stubGlobal(
        'fetch',
        vi.fn().mockResolvedValue({
          ok: true,
          status: 200,
          headers: new Headers({ 'content-type': 'application/json' }),
          json: async () => ({ data: { items, total: 1, page: 1, limit: 20 } }),
        }),
      );
      expect(await adminApi[method]()).toEqual({ data: items, meta: { total: 1 } });
    },
  );
});
