import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient, ApiException } from '../../lib/http/api-client';
import {
  MAX_CV_FILE_SIZE_BYTES,
  validateCandidateCvFile,
  getCandidateCvDownloadUrl,
  listCandidateCvs,
  uploadCandidateCv,
  deleteCandidateCv,
  setDefaultCandidateCv,
  type CvDto,
} from './candidate-cv.api';

afterEach(() => vi.restoreAllMocks());

describe('FE1 candidate-cv.api — Real API integration & N/A/B validation (UI08, FE14–FE16)', () => {
  it('propagates unauthenticated CV reads instead of returning localStorage mocks', async () => {
    const lsSpy = vi.spyOn(Storage.prototype, 'getItem');
    vi.spyOn(apiClient, 'get').mockRejectedValue(new ApiException(401, { code: 'UNAUTHORIZED' }));
    await expect(listCandidateCvs()).rejects.toMatchObject({ status: 401 });
    expect(lsSpy).not.toHaveBeenCalled();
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

  it('[N] accepts valid PDF file and uploads via multipart FormData to /api/candidate/cvs', async () => {
    const dto: CvDto = {
      id: 'cv-101',
      fileName: 'PhanVietThien_CV.pdf',
      fileSize: 1024,
      fileUrl: '/api/candidate/cvs/cv-101/download',
      status: 'SCANNING',
      isDefault: true,
      uploadedAt: '2026-12-12T04:00:00Z',
      applicationCount: 0,
    };
    const postSpy = vi.spyOn(apiClient, 'post').mockResolvedValue(dto);
    const file = new File(['%PDF-1.7 content'], 'PhanVietThien_CV.pdf', {
      type: 'application/pdf',
    });

    const result = await uploadCandidateCv(file);
    expect(result).toEqual(dto);
    expect(postSpy).toHaveBeenCalledWith('/api/candidate/cvs', expect.any(FormData));
  });

  it('[B] accepts exact 5MB boundary PDF file', () => {
    const exact5Mb = new File([new Uint8Array(MAX_CV_FILE_SIZE_BYTES)], 'boundary-5mb.pdf', {
      type: 'application/pdf',
    });
    expect(() => validateCandidateCvFile(exact5Mb)).not.toThrow();
  });

  it('[A] rejects 5MB + 1 byte oversized PDF file', () => {
    const over5Mb = new File([new Uint8Array(MAX_CV_FILE_SIZE_BYTES + 1)], 'over-5mb.pdf', {
      type: 'application/pdf',
    });
    expect(() => validateCandidateCvFile(over5Mb)).toThrow(/tối đa 5MB/);
  });

  it('[A] rejects 0-byte empty PDF file (lower boundary defect guard)', () => {
    const emptyPdf = new File([], 'empty.pdf', { type: 'application/pdf' });
    expect(() => validateCandidateCvFile(emptyPdf)).toThrow(/không được rỗng/);
  });

  it('[A] rejects non-PDF file type and extension', () => {
    const docxFile = new File(['hello'], 'resume.docx', {
      type: 'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
    });
    expect(() => validateCandidateCvFile(docxFile)).toThrow(/chỉ chấp nhận tệp định dạng PDF/);
  });

  it('[A] rejects password-protected or encrypted PDF filenames', () => {
    const encFile = new File(['abc'], 'my-encrypted-cv.pdf', { type: 'application/pdf' });
    expect(() => validateCandidateCvFile(encFile)).toThrow(/bảo vệ bằng mật khẩu/);
  });

  it('[N/A] sets default CV and rejects blank cvId', async () => {
    const postSpy = vi.spyOn(apiClient, 'post').mockResolvedValue(undefined);
    await setDefaultCandidateCv('cv-202');
    expect(postSpy).toHaveBeenCalledWith('/api/candidate/cvs/cv-202/default');
    await expect(setDefaultCandidateCv('   ')).rejects.toThrow(/Mã CV không hợp lệ/);
  });

  it('[N/A] builds encoded download URL and rejects empty cvId', () => {
    expect(getCandidateCvDownloadUrl('cv 1/2')).toBe('/api/candidate/cvs/cv%201%2F2/download');
    expect(() => getCandidateCvDownloadUrl('')).toThrow(/Mã CV không hợp lệ/);
  });
});
