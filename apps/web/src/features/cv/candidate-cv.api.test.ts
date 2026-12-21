import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient, ApiException } from '../../lib/http/api-client';
import {
  listCandidateCvs,
  uploadCandidateCv,
  deleteCandidateCv,
  getCandidateCvDownloadUrl,
  MAX_CV_FILE_SIZE_BYTES,
} from './candidate-cv.api';

afterEach(() => vi.restoreAllMocks());

describe('CV permission failures never become local demo success by default', () => {
  it('propagates unauthenticated CV reads instead of showing invented CVs', async () => {
    vi.spyOn(apiClient, 'get').mockRejectedValue(new ApiException(401, { code: 'UNAUTHORIZED' }));
    await expect(listCandidateCvs()).rejects.toMatchObject({ status: 401 });
  });
  it('propagates forbidden uploads instead of claiming SCANNING success', async () => {
    vi.spyOn(apiClient, 'post').mockRejectedValue(new ApiException(403, { code: 'FORBIDDEN' }));
    await expect(
      uploadCandidateCv(new File(['demo'], 'resume.pdf', { type: 'application/pdf' })),
    ).rejects.toMatchObject({ status: 403 });
  });
  it('propagates forbidden deletion instead of deleting only a local mock', async () => {
    vi.spyOn(apiClient, 'delete').mockRejectedValue(new ApiException(403, { code: 'FORBIDDEN' }));
    await expect(deleteCandidateCv('other-candidate-cv')).rejects.toMatchObject({ status: 403 });
  });
  it('enforces BR06 client validation (PDF only, 0 byte, 10 MiB max) and allows valid 6 MiB PDF', async () => {
    const postSpy = vi.spyOn(apiClient, 'post').mockResolvedValue({
      id: 'cv-1',
      fileName: 'valid-6mb.pdf',
      fileSize: 6 * 1024 * 1024,
      fileUrl: '/api/cv/cv-1/download',
      status: 'READY',
      isDefault: true,
      uploadedAt: '2026-12-15T00:00:00Z',
      applicationCount: 0,
    });
    await expect(
      uploadCandidateCv(new File([], 'empty.pdf', { type: 'application/pdf' })),
    ).rejects.toThrow('rỗng');
    await expect(
      uploadCandidateCv(
        new File([new Uint8Array(MAX_CV_FILE_SIZE_BYTES + 1)], 'huge.pdf', {
          type: 'application/pdf',
        }),
      ),
    ).rejects.toThrow('10 MiB');
    await expect(
      uploadCandidateCv(new File(['abc'], 'notes.docx', { type: 'text/plain' })),
    ).rejects.toThrow('PDF');
    await expect(
      uploadCandidateCv(
        new File([new Uint8Array(6 * 1024 * 1024)], 'valid-6mb.pdf', { type: 'application/pdf' }),
      ),
    ).resolves.toMatchObject({ id: 'cv-1', status: 'READY' });
    expect(postSpy).toHaveBeenCalledTimes(1);
  });
  it('fetches signed download URL with optional companyId scope', async () => {
    const getSpy = vi
      .spyOn(apiClient, 'get')
      .mockResolvedValue({ url: 'http://127.0.0.1:9000/rms-cv/signed' });
    const url = await getCandidateCvDownloadUrl('cv-1', 'comp-1');
    expect(url).toBe('http://127.0.0.1:9000/rms-cv/signed');
    expect(getSpy).toHaveBeenCalledWith('/api/cv/cv-1/download', {
      params: { companyId: 'comp-1' },
    });
  });
});
