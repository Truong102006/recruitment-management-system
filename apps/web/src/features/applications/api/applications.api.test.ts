import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient, ApiException } from '../../../lib/http/api-client';
import { applicationsApi } from './applications.api';

afterEach(() => vi.restoreAllMocks());

describe('applicationsApi uses canonical BE routes with zero mock fallback', () => {
  it('calls GET /api/applications with companyId and query filters', async () => {
    const getSpy = vi.spyOn(apiClient, 'get').mockResolvedValue({
      data: [{ applicationId: 'a1', jobId: 'j1', status: 'SUBMITTED' }],
      meta: { total: 1 },
    });
    const res = await applicationsApi.getCompanyApplications('comp-1', {
      status: 'SUBMITTED',
      q: 'An',
    });
    expect(getSpy).toHaveBeenCalledWith('/api/applications', {
      params: { companyId: 'comp-1', status: 'SUBMITTED', q: 'An' },
    });
    expect(res.data[0]?.jobTitle).toBe('');
  });

  it('calls POST /api/applications/:id/review (not PATCH) and propagates errors', async () => {
    const postSpy = vi
      .spyOn(apiClient, 'post')
      .mockResolvedValueOnce({ applicationId: 'a1', status: 'SCREENING', version: 2 })
      .mockRejectedValueOnce(new ApiException(409, { code: 'STATE_CONFLICT' }));

    await applicationsApi.reviewApplication('a1', { status: 'SCREENING', version: 1 });
    expect(postSpy).toHaveBeenCalledWith('/api/applications/a1/review', {
      status: 'SCREENING',
      version: 1,
    });
    await expect(
      applicationsApi.reviewApplication('a1', { status: 'SHORTLISTED', version: 1 }),
    ).rejects.toMatchObject({ status: 409 });
  });

  it('resolves pending CV change request and routes approve/reject to /api/cv-change/:requestId', async () => {
    vi.spyOn(apiClient, 'get')
      .mockResolvedValueOnce({ applicationId: 'app-9', jobId: 'j1' })
      .mockResolvedValueOnce({
        requestId: 'req-77',
        requestVersion: 0,
        newCvId: 'cv-2',
        createdAt: '2026-12-15T00:00:00Z',
      });
    const postSpy = vi.spyOn(apiClient, 'post').mockResolvedValue({ applicationId: 'app-9' });

    await applicationsApi.getApplicationDetail('app-9', 'comp-1');
    await applicationsApi.reviewCvChange('app-9', { applicationVersion: 1, requestVersion: 0 });
    expect(postSpy).toHaveBeenCalledWith('/api/cv-change/req-77/approve', {
      applicationVersion: 1,
      requestVersion: 0,
    });

    await applicationsApi.rejectCvChange(
      'req-78',
      { applicationVersion: 1, requestVersion: 0, reason: 'Thiếu kinh nghiệm' },
      'app-9',
    );
    expect(postSpy).toHaveBeenCalledWith('/api/cv-change/req-78/reject', {
      applicationVersion: 1,
      requestVersion: 0,
      reason: 'Thiếu kinh nghiệm',
    });
  });

  it('throws 409 when approving with no pending CV change request', async () => {
    vi.spyOn(apiClient, 'get').mockResolvedValueOnce(null);
    await expect(
      applicationsApi.reviewCvChange('app-no-req', { applicationVersion: 1, requestVersion: 0 }),
    ).rejects.toMatchObject({ status: 409 });
  });
});
