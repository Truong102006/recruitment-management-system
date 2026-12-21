import React, { useState, useEffect, useCallback, useRef } from 'react';
import {
  listCandidateCvs,
  uploadCandidateCv,
  deleteCandidateCv,
  getCandidateCvDownloadUrl,
  isCvReady,
  MAX_CV_COUNT,
  type CvDto,
  type CvStatus,
} from './candidate-cv.api';
import { Button } from '../../components/ui/button';
import { StatusBadge } from '../../components/ui/status-badge';
import { Alert } from '../../components/ui/alert';

function renderCvStatusBadge(status: CvStatus) {
  switch (status) {
    case 'READY':
    case 'ACTIVE':
      return <StatusBadge status="ACTIVE" customLabel="Sẵn sàng" />;
    case 'SCANNING':
      return <StatusBadge status="PENDING" customLabel="SCANNING" />;
    case 'QUARANTINED':
      return <StatusBadge status="PENDING" customLabel="Đang chờ quét" />;
    case 'REJECTED':
      return <StatusBadge status="REJECTED" customLabel="Bị từ chối" />;
    case 'PENDING_UPLOAD':
      return <StatusBadge status="PENDING" customLabel="Đang tải lên" />;
    case 'DELETE_PENDING':
      return <StatusBadge status="CANCELLED" customLabel="Đang xóa" />;
  }
}

export function CvListPage() {
  const [cvs, setCvs] = useState<CvDto[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [isUploading, setIsUploading] = useState<boolean>(false);
  const [uploadProgress, setUploadProgress] = useState<number>(0);
  const [openingCvId, setOpeningCvId] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState<string | null>(null);

  const fileInputRef = useRef<HTMLInputElement | null>(null);

  const fetchCvs = useCallback(async (showSpinner = true) => {
    if (showSpinner) setIsLoading(true);
    try {
      const data = await listCandidateCvs();
      setCvs(data);
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: string }).message)
          : 'Đã xảy ra lỗi khi tải danh sách CV.';
      setError(msg);
    } finally {
      if (showSpinner) setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    void fetchCvs(true);
  }, [fetchCvs]);

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setError(null);
    setSuccess(null);
    setIsUploading(true);
    setUploadProgress(20);

    const progressTimer = setInterval(() => {
      setUploadProgress((prev) => (prev >= 90 ? prev : prev + 30));
    }, 150);

    try {
      const newCv = await uploadCandidateCv(file);
      clearInterval(progressTimer);
      setUploadProgress(100);

      setCvs((prev) => [newCv, ...prev.filter((item) => item.id !== newCv.id)]);
      const statusNote = isCvReady(newCv)
        ? 'Trạng thái: Sẵn sàng ứng tuyển.'
        : 'Trạng thái: Đang quét an toàn.';
      setSuccess(`Tải lên CV "${file.name}" thành công! ${statusNote}`);
      void fetchCvs(false);
    } catch (err: unknown) {
      clearInterval(progressTimer);
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: string }).message)
          : 'Tải lên CV thất bại.';
      setError(msg);
      // Refresh quietly so any server-recorded REJECTED CV row is visible and removable.
      void listCandidateCvs()
        .then(setCvs)
        .catch(() => undefined);
    } finally {
      setIsUploading(false);
      setUploadProgress(0);
      if (fileInputRef.current) {
        fileInputRef.current.value = '';
      }
    }
  };

  const handleViewCv = async (cv: CvDto) => {
    setError(null);
    setOpeningCvId(cv.id);
    try {
      const url = await getCandidateCvDownloadUrl(cv.id);
      window.open(url, '_blank', 'noopener,noreferrer');
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: string }).message)
          : 'Không thể tạo liên kết xem CV.';
      setError(msg);
    } finally {
      setOpeningCvId(null);
    }
  };

  const handleDeleteCv = async (cv: CvDto) => {
    setError(null);
    setSuccess(null);

    if (cv.applicationCount > 0 || cv.referenced) {
      setError(
        cv.applicationCount > 0
          ? `Không thể xóa CV "${cv.fileName}" vì đang được sử dụng trong ${cv.applicationCount} hồ sơ ứng tuyển đang hoạt động.`
          : `Không thể xóa CV "${cv.fileName}" vì đang được tham chiếu trong lịch sử hồ sơ hoặc đề nghị thay CV.`,
      );
      return;
    }

    const confirmDelete = window.confirm(`Bạn có chắc chắn muốn xóa bản CV "${cv.fileName}"?`);
    if (!confirmDelete) return;

    try {
      await deleteCandidateCv(cv.id);
      setCvs((prev) => prev.filter((item) => item.id !== cv.id));
      setSuccess(`Đã xóa thành công CV "${cv.fileName}".`);
    } catch (err: unknown) {
      const msg =
        err && typeof err === 'object' && 'message' in err
          ? String((err as { message: string }).message)
          : 'Không thể xóa CV.';
      setError(msg);
    }
  };

  const formatFileSize = (bytes: number) => {
    if (bytes < 1024) {
      return `${bytes} B`;
    }
    if (bytes < 1024 * 1024) {
      return `${(bytes / 1024).toFixed(1)} KB`;
    }
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  };

  const isQuotaReached = cvs.length >= MAX_CV_COUNT;

  return (
    <div
      data-testid="cv-list-page"
      style={{ maxWidth: '960px', margin: '0 auto', padding: 'var(--space-6) var(--space-4)' }}
    >
      <div
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'flex-start',
          flexWrap: 'wrap',
          gap: 'var(--space-4)',
          marginBottom: 'var(--space-6)',
        }}
      >
        <div>
          <h1
            style={{
              fontSize: 'var(--font-size-2xl)',
              fontWeight: 'var(--font-weight-bold)',
              color: 'var(--color-foreground)',
            }}
          >
            Quản lý CV cá nhân (UI08)
          </h1>
          <p
            style={{
              color: 'var(--color-muted)',
              fontSize: 'var(--font-size-sm)',
              marginTop: 'var(--space-1)',
            }}
          >
            Tải lên và lưu trữ các bản CV PDF (tối đa 10 MiB/tệp,{' '}
            <strong data-testid="cv-quota-counter">
              {cvs.length} / {MAX_CV_COUNT}
            </strong>{' '}
            bản CV chưa xóa).
          </p>
        </div>

        <div>
          <input
            ref={fileInputRef}
            type="file"
            accept=".pdf,application/pdf"
            onChange={handleFileChange}
            style={{ display: 'none' }}
            id="cv-file-upload-input"
            aria-label="Tải lên tệp CV PDF"
          />
          <Button
            variant="primary"
            onClick={() => fileInputRef.current?.click()}
            isLoading={isUploading}
            disabled={isQuotaReached || isUploading}
          >
            + Tải lên CV mới
          </Button>
        </div>
      </div>

      {isUploading && (
        <div
          style={{
            marginBottom: 'var(--space-6)',
            backgroundColor: 'var(--color-surface)',
            padding: 'var(--space-4)',
            borderRadius: 'var(--radius-md)',
            border: '1px solid var(--color-border)',
          }}
        >
          <div
            style={{
              display: 'flex',
              justifyContent: 'space-between',
              fontSize: 'var(--font-size-sm)',
              marginBottom: 'var(--space-2)',
            }}
          >
            <span>Đang tải lên và quét an toàn mã độc...</span>
            <span>{uploadProgress}%</span>
          </div>
          <div
            style={{
              width: '100%',
              height: '8px',
              backgroundColor: 'var(--color-border)',
              borderRadius: 'var(--radius-full)',
              overflow: 'hidden',
            }}
          >
            <div
              style={{
                width: `${uploadProgress}%`,
                height: '100%',
                backgroundColor: 'var(--color-primary)',
                transition: 'width 0.2s ease',
              }}
            />
          </div>
        </div>
      )}

      {error && (
        <div style={{ marginBottom: 'var(--space-4)' }}>
          <Alert variant="error">{error}</Alert>
        </div>
      )}

      {success && (
        <div style={{ marginBottom: 'var(--space-4)' }}>
          <Alert variant="success">{success}</Alert>
        </div>
      )}

      {isLoading ? (
        <div
          style={{ textAlign: 'center', padding: 'var(--space-12) 0', color: 'var(--color-muted)' }}
        >
          Đang tải danh sách CV...
        </div>
      ) : cvs.length === 0 ? (
        <div
          style={{
            textAlign: 'center',
            padding: 'var(--space-12) var(--space-4)',
            backgroundColor: 'var(--color-surface)',
            borderRadius: 'var(--radius-lg)',
            border: '1px solid var(--color-border)',
          }}
        >
          <div style={{ fontSize: '40px', marginBottom: 'var(--space-2)' }}>📄</div>
          <h2
            style={{
              fontSize: 'var(--font-size-lg)',
              fontWeight: 'var(--font-weight-semibold)',
              marginBottom: 'var(--space-2)',
            }}
          >
            Bạn chưa tải lên bản CV nào
          </h2>
          <p
            style={{
              color: 'var(--color-muted)',
              fontSize: 'var(--font-size-sm)',
              marginBottom: 'var(--space-4)',
            }}
          >
            Hỗ trợ định dạng PDF tiêu chuẩn, dung lượng tối đa 10 MiB.
          </p>
          <Button variant="primary" onClick={() => fileInputRef.current?.click()}>
            Tải lên CV đầu tiên
          </Button>
        </div>
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-4)' }}>
          {cvs.map((cv) => (
            <div
              key={cv.id}
              className="card"
              data-testid={`cv-item-${cv.id}`}
              style={{
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: 'var(--space-4)',
                backgroundColor: 'var(--card)',
                borderRadius: '18px',
                border: '1px solid var(--hair)',
                padding: '20px 24px',
                boxShadow: 'var(--sh-s)',
                transition: 'transform 0.3s var(--spring), box-shadow 0.25s',
              }}
            >
              <div style={{ display: 'flex', alignItems: 'center', gap: 'var(--space-4)' }}>
                <div
                  style={{
                    width: '44px',
                    height: '44px',
                    borderRadius: 'var(--radius-md)',
                    backgroundColor: 'var(--color-primary-bg, rgba(37, 99, 235, 0.1))',
                    color: 'var(--color-primary)',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'center',
                    fontWeight: 'bold',
                    fontSize: '14px',
                  }}
                >
                  PDF
                </div>

                <div>
                  <div
                    style={{
                      display: 'flex',
                      alignItems: 'center',
                      gap: 'var(--space-2)',
                      flexWrap: 'wrap',
                    }}
                  >
                    <span
                      style={{
                        fontWeight: 'var(--font-weight-bold)',
                        fontSize: 'var(--font-size-base)',
                        color: 'var(--color-foreground)',
                      }}
                    >
                      {cv.fileName}
                    </span>
                    {cv.isDefault && (
                      <span
                        style={{
                          fontSize: 'var(--font-size-xs)',
                          backgroundColor: 'var(--color-success-bg, rgba(34, 197, 94, 0.1))',
                          color: 'var(--color-success, #16a34a)',
                          padding: 'var(--space-1) var(--space-2)',
                          borderRadius: 'var(--radius-sm)',
                          fontWeight: 'var(--font-weight-medium)',
                        }}
                      >
                        Mặc định (mới nhất)
                      </span>
                    )}
                    {renderCvStatusBadge(cv.status)}
                  </div>

                  <div
                    style={{
                      fontSize: 'var(--font-size-xs)',
                      color: 'var(--color-muted)',
                      marginTop: 'var(--space-1)',
                    }}
                  >
                    Dung lượng: {formatFileSize(cv.fileSize)} • Tải lên:{' '}
                    {new Date(cv.uploadedAt).toLocaleDateString('vi-VN')}
                    {cv.applicationCount > 0 && ` • Đang dùng trong ${cv.applicationCount} hồ sơ`}
                    {cv.status === 'REJECTED' && cv.scanReason && ` • Lý do: ${cv.scanReason}`}
                  </div>
                </div>
              </div>

              <div style={{ display: 'flex', gap: 'var(--space-2)' }}>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={!isCvReady(cv) || openingCvId === cv.id}
                  isLoading={openingCvId === cv.id}
                  onClick={() => void handleViewCv(cv)}
                >
                  Xem
                </Button>

                <Button variant="danger" size="sm" onClick={() => void handleDeleteCv(cv)}>
                  Xóa
                </Button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
