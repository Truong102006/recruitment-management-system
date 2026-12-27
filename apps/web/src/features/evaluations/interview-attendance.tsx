import { useEffect, useState, type FormEvent } from 'react';
import { apiClient, ApiException } from '../../lib/http/api-client';

import './interview-forms.css';

const statuses: Record<string, string> = {
  CONFIRMED: 'Đã xác nhận',
  COMPLETED: 'Đã hoàn tất',
  NO_SHOW: 'Vắng mặt',
  CANCELLED: 'Đã hủy',
  PROPOSED: 'Đã đề xuất',
  EXPIRED: 'Đã hết hạn',
  DECLINED: 'Đã từ chối',
};

interface Participant {
  userId: string;
  participantRole: string;
  attendance: string;
  attendanceReason: string | null;
  version: number;
  hasScorecard: boolean;
}

interface AttendanceContext {
  id: string;
  version: number;
  status: string;
  endAt: string;
  serverTime: string;
  participants: Participant[];
}

export function InterviewAttendance({
  interviewId,
  participantNames,
  onFinalized,
}: {
  interviewId: string;
  participantNames?: Record<string, string>;
  onFinalized?: () => void;
}) {
  const base = `/interviews/${encodeURIComponent(interviewId)}`;
  const [context, setContext] = useState<AttendanceContext>();
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);
  const [revision, setRevision] = useState(0);

  useEffect(() => {
    const request = new AbortController();
    void apiClient
      .get<AttendanceContext>(base + '/evaluation-context', { signal: request.signal })
      .then(
        (data) => {
          if (!request.signal.aborted) setContext(data);
        },
        () => {
          if (!request.signal.aborted) setError('Không thể tải dữ liệu điểm danh.');
        },
      );
    return () => request.abort();
  }, [base, revision]);

  async function mutate(action: () => Promise<unknown>, completed = false) {
    setBusy(true);
    setError('');
    try {
      await action();
      setRevision((value) => value + 1);
      if (completed) onFinalized?.();
    } catch (exception) {
      setError(
        exception instanceof ApiException
          ? exception.message
          : 'Không thể cập nhật buổi phỏng vấn.',
      );
    } finally {
      setBusy(false);
    }
  }

  function record(event: FormEvent<HTMLFormElement>, participant: Participant) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    void mutate(() =>
      apiClient.patch(base + '/attendance', {
        participantId: participant.userId,
        version: participant.version,
        attendance: values.get('attendance'),
        reason: values.get('reason'),
      }),
    );
  }

  const current = context?.id === interviewId ? context : undefined;
  const canEdit =
    current?.status === 'CONFIRMED' && Date.parse(current.serverTime) >= Date.parse(current.endAt);
  return (
    <section className="interview-form">
      <div className="interview-form-head">
        <h2>Điểm danh phỏng vấn</h2>
        {current && (
          <span role="status" className="interview-status" data-status={current.status}>
            {statuses[current.status] ?? current.status}
          </span>
        )}
      </div>
      {error && <p role="alert">{error}</p>}
      {current && (
        <>
          {current.participants.map((participant) => {
            const candidate = participant.participantRole === 'CANDIDATE';
            const role = candidate ? 'Ứng viên' : 'Người phỏng vấn';
            const name = participantNames?.[participant.userId] || role;
            const initials = name
              .trim()
              .split(/\s+/)
              .slice(-2)
              .map((word) => word.charAt(0))
              .join('')
              .toUpperCase();
            return (
              <form
                key={participant.userId + ':' + participant.version}
                onSubmit={(event) => record(event, participant)}
              >
                <fieldset
                  className="attendance-row"
                  aria-label={role + ' – ' + name}
                  disabled={busy || !canEdit}
                >
                  <div className="attendance-person">
                    <span
                      aria-hidden="true"
                      className={candidate ? 'person-avatar candidate' : 'person-avatar'}
                    >
                      {initials}
                    </span>
                    <div>
                      <strong>{name}</strong>
                      {name !== role && <small>{role}</small>}
                      {participant.hasScorecard && (
                        <small className="scorecard-saved">Đã có phiếu đánh giá</small>
                      )}
                    </div>
                  </div>
                  <label>
                    Điểm danh
                    <select name="attendance" defaultValue={participant.attendance}>
                      <option value="UNKNOWN">Chưa xác định</option>
                      <option value="ATTENDED">Đã tham dự</option>
                      <option value="ABSENT">Vắng mặt</option>
                    </select>
                  </label>
                  <label>
                    Lý do vắng{' '}
                    <input
                      name="reason"
                      placeholder="Nếu vắng mặt"
                      defaultValue={participant.attendanceReason ?? ''}
                    />
                  </label>

                  <button className="btn" type="submit">
                    Lưu điểm danh
                  </button>
                </fieldset>
              </form>
            );
          })}
          <div className="attendance-actions">
            <button
              className="btn primary"
              type="button"
              disabled={busy || !canEdit}
              onClick={() =>
                void mutate(
                  () => apiClient.post(base + '/complete', { version: current.version }),
                  true,
                )
              }
            >
              Hoàn tất phỏng vấn
            </button>
            <form
              onSubmit={(event) => {
                event.preventDefault();
                const reason = new FormData(event.currentTarget).get('reason');
                void mutate(
                  () => apiClient.post(base + '/no-show', { version: current.version, reason }),
                  true,
                );
              }}
            >
              <fieldset disabled={busy || !canEdit}>
                <label>
                  Lý do chốt vắng mặt <input name="reason" placeholder="Nhập lý do" required />
                </label>
                <button className="btn danger" type="submit">
                  Chốt vắng mặt
                </button>
              </fieldset>
            </form>
          </div>
        </>
      )}
    </section>
  );
}
