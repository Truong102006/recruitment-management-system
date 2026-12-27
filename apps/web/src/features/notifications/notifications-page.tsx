import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { apiClient } from '../../lib/http/api-client';
import { Button } from '../../components/ui/button';
import { Alert } from '../../components/ui/alert';
import type { NotificationDto, NotificationsPageResponse } from '@rms/contracts/public';

const PAGE_SIZE = 20;
const TARGET_PATHS = {
  APPLICATION: '/candidate/applications/',
  INTERVIEW: '/interviews/',
  COMPANY: '/recruiter/company',
  JOB: '/jobs/',
};
const TARGET_API_PATHS = {
  APPLICATION: '/applications/',
  INTERVIEW: '/interviews/',
  COMPANY: '/companies/',
  JOB: '/jobs/',
};

export function NotificationsPage() {
  const navigate = useNavigate();
  const [page, setPage] = useState(1);
  const [reload, setReload] = useState(0);
  const [response, setResponse] = useState<NotificationsPageResponse>();
  const [error, setError] = useState('');
  const [feedback, setFeedback] = useState('');
  const [busy, setBusy] = useState(false);

  useEffect(() => {
    const request = new AbortController();
    void apiClient
      .get<NotificationsPageResponse>('/notifications', {
        params: { page, pageSize: PAGE_SIZE },
        signal: request.signal,
      })
      .then(
        (data) => {
          if (!request.signal.aborted) setResponse(data);
        },
        () => {
          if (!request.signal.aborted) setError('Đã xảy ra lỗi khi tải danh sách thông báo.');
        },
      );
    return () => request.abort();
  }, [page, reload]);

  async function markRead(notifications: NotificationDto[]) {
    setBusy(true);
    setFeedback('');
    setError('');
    const updates = await Promise.allSettled(
      notifications.map(({ id }) =>
        apiClient.patch(`/notifications/${encodeURIComponent(id)}/read`),
      ),
    );
    setReload((value) => value + 1);
    setBusy(false);
    if (updates.some(({ status }) => status === 'rejected')) {
      setError('Không thể cập nhật thông báo. Vui lòng kiểm tra quyền truy cập.');
      return false;
    }
    setFeedback('Đã đánh dấu ' + notifications.length + ' thông báo là đã đọc.');
    return true;
  }

  async function openNotification(notification: NotificationDto) {
    const id = encodeURIComponent(notification.targetId);
    const target = TARGET_PATHS[notification.targetType];
    setFeedback('');
    setError('');
    try {
      await apiClient.get(TARGET_API_PATHS[notification.targetType] + id);
    } catch {
      setError('Tài nguyên đích không còn khả dụng hoặc bạn không có quyền truy cập.');
      return;
    }
    if (!notification.readAt && !(await markRead([notification]))) return;
    navigate(notification.targetType === 'COMPANY' ? target : target + id);
  }

  function changePage(next: number) {
    setResponse(undefined);
    setFeedback('');
    setError('');
    setPage(next);
  }

  const unreadOnPage = response?.data.filter((notification) => !notification.readAt) ?? [];

  return (
    <section
      data-testid="notifications-page"
      style={{
        maxWidth: 800,
        margin: '0 auto',
        padding: '1.5rem',
        display: 'grid',
        gap: '1rem',
        overflowWrap: 'anywhere',
      }}
    >
      <h1 className="page-title">Thông báo hệ thống</h1>
      {response && (
        <div style={{ display: 'flex', alignItems: 'center', gap: '1rem', flexWrap: 'wrap' }}>
          <p role="status" data-testid="notifications-unread-count">
            Chưa đọc {response.meta.unreadCount}
          </p>
          {unreadOnPage.length > 0 && (
            <Button
              variant="outline"
              size="sm"
              disabled={busy}
              onClick={() => void markRead(unreadOnPage)}
            >
              Đánh dấu đã đọc trên trang này
            </Button>
          )}
        </div>
      )}
      {feedback && (
        <p role="status" style={{ color: 'var(--p2f)' }}>
          {feedback}
        </p>
      )}
      {error && <Alert variant="error">{error}</Alert>}
      {!response && !error && <p role="status">Đang tải thông báo…</p>}
      {response &&
        (response.data.length === 0 ? (
          <h2>Không có thông báo mới</h2>
        ) : (
          <ul style={{ listStyle: 'none', padding: 0, display: 'grid', gap: '0.75rem' }}>
            {response.data.map((notification) => (
              <li
                key={notification.id}
                className="card"
                data-testid={`notification-${notification.id}`}
                style={{
                  padding: '1rem',
                  display: 'flex',
                  alignItems: 'center',
                  flexWrap: 'wrap',
                  gap: '12px',
                  borderColor: notification.readAt ? undefined : 'var(--color-primary)',
                }}
              >
                <button
                  type="button"
                  disabled={busy}
                  onClick={() => void openNotification(notification)}
                  style={{
                    display: 'grid',
                    flex: '1 1 100%',
                    minWidth: 0,
                    gap: 6,
                    color: 'var(--ink)',
                    padding: 0,
                    background: 'none',
                    border: 0,
                    textAlign: 'left',
                    cursor: 'pointer',
                  }}
                >
                  <strong>{notification.title}</strong>
                  <span style={{ color: 'var(--ink2)', fontSize: 14 }}>{notification.content}</span>
                </button>
                <time
                  style={{ fontSize: 13, color: 'var(--muted)', marginRight: 'auto' }}
                  dateTime={notification.createdAt}
                >
                  {new Date(notification.createdAt).toLocaleString('vi-VN', {
                    timeZone: 'Asia/Ho_Chi_Minh',
                  })}
                </time>
                {!notification.readAt && (
                  <Button
                    variant="outline"
                    size="sm"
                    disabled={busy}
                    onClick={() => void markRead([notification])}
                  >
                    Đánh dấu đã đọc
                  </Button>
                )}
              </li>
            ))}
          </ul>
        ))}
      {response && response.meta.total > PAGE_SIZE && (
        <nav
          aria-label="Phân trang thông báo"
          style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}
        >
          <Button size="sm" disabled={busy || page === 1} onClick={() => changePage(page - 1)}>
            Trang trước
          </Button>
          <span>Trang {page}</span>
          <Button
            size="sm"
            disabled={busy || page * PAGE_SIZE >= response.meta.total}
            onClick={() => changePage(page + 1)}
          >
            Trang sau
          </Button>
        </nav>
      )}
    </section>
  );
}
