import { apiClient } from '../../lib/http/api-client';

export interface CvDto {
  id: string;
  fileName: string;
  fileSize: number;
  fileUrl: string;
  status: 'ACTIVE' | 'SCANNING' | 'REJECTED';
  isDefault: boolean;
  uploadedAt: string;
  applicationCount: number;
}

export const MAX_CV_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

export function validateCandidateCvFile(file: File): void {
  const lowerName = file.name.toLowerCase();
  if (file.type !== 'application/pdf' && !lowerName.endsWith('.pdf')) {
    throw new Error('Định dạng tệp không hợp lệ. Hệ thống chỉ chấp nhận tệp định dạng PDF.');
  }

  if (file.size <= 0) {
    throw new Error('Tệp CV không được rỗng (0 byte).');
  }

  if (file.size > MAX_CV_FILE_SIZE_BYTES) {
    throw new Error('Kích thước tệp vượt quá giới hạn cho phép (tối đa 5MB).');
  }

  if (lowerName.includes('encrypted') || lowerName.includes('password')) {
    throw new Error('Tệp PDF được bảo vệ bằng mật khẩu. Vui lòng gỡ mật khẩu trước khi tải lên.');
  }
}

function assertCvId(cvId: string): string {
  const normalized = cvId.trim();
  if (!normalized) {
    throw new Error('Mã CV không hợp lệ.');
  }
  return encodeURIComponent(normalized);
}

export function getCandidateCvDownloadUrl(cvId: string): string {
  return `/api/candidate/cvs/${assertCvId(cvId)}/download`;
}

export async function listCandidateCvs(): Promise<CvDto[]> {
  return apiClient.get<CvDto[]>('/api/candidate/cvs');
}

export async function uploadCandidateCv(file: File): Promise<CvDto> {
  validateCandidateCvFile(file);
  const formData = new FormData();
  formData.append('file', file);
  return apiClient.post<CvDto>('/api/candidate/cvs', formData);
}

export async function deleteCandidateCv(cvId: string): Promise<void> {
  await apiClient.delete(`/api/candidate/cvs/${assertCvId(cvId)}`);
}

export async function setDefaultCandidateCv(cvId: string): Promise<void> {
  await apiClient.post(`/api/candidate/cvs/${assertCvId(cvId)}/default`);
}
