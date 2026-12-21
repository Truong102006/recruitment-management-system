import { apiClient } from '../../lib/http/api-client';

export const MAX_CV_FILE_SIZE_BYTES = 10_485_760; // 10 MiB (BR06)
export const MAX_CV_COUNT = 20;

export type CvStatus =
  | 'READY'
  | 'ACTIVE'
  | 'SCANNING'
  | 'QUARANTINED'
  | 'REJECTED'
  | 'PENDING_UPLOAD'
  | 'DELETE_PENDING';

export interface CvDto {
  id: string;
  fileName: string;
  fileSize: number;
  fileUrl: string;
  status: CvStatus;
  isDefault: boolean;
  uploadedAt: string;
  applicationCount: number;
  referenced?: boolean;
  versionNo?: number;
  scanReason?: string | null;
}

export function isCvReady(cv: Pick<CvDto, 'status'>): boolean {
  return cv.status === 'READY' || cv.status === 'ACTIVE';
}

export async function listCandidateCvs(): Promise<CvDto[]> {
  return apiClient.get<CvDto[]>('/api/candidate/cvs');
}

export async function uploadCandidateCv(file: File): Promise<CvDto> {
  const hasPdfExt = file.name.toLowerCase().endsWith('.pdf');
  const baseMime = (file.type || '').split(';')[0]?.trim().toLowerCase() ?? '';
  if (!hasPdfExt || (baseMime !== '' && baseMime !== 'application/pdf')) {
    throw new Error('Định dạng tệp không hợp lệ. Hệ thống chỉ chấp nhận tệp định dạng PDF.');
  }

  if (file.size === 0) {
    throw new Error('Tệp CV rỗng (0 byte). Vui lòng chọn tệp PDF hợp lệ.');
  }

  if (file.size > MAX_CV_FILE_SIZE_BYTES) {
    throw new Error('Kích thước tệp vượt quá giới hạn cho phép (tối đa 10 MiB).');
  }

  const formData = new FormData();
  formData.append('file', file);
  return apiClient.post<CvDto>('/api/candidate/cvs', formData);
}

export async function getCandidateCvDownloadUrl(cvId: string, companyId?: string): Promise<string> {
  const response = await apiClient.get<{ url: string }>(
    `/api/cv/${encodeURIComponent(cvId)}/download`,
    { params: companyId ? { companyId } : undefined },
  );
  return response.url;
}

export async function deleteCandidateCv(cvId: string): Promise<void> {
  await apiClient.delete(`/api/candidate/cvs/${encodeURIComponent(cvId)}`);
}
