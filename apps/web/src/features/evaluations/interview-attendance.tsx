import { useEffect, useState, type FormEvent } from 'react';
import { apiClient, ApiException } from '../../lib/http/api-client';

import './interview-forms.css';

const statuses: Record<string, string> = {
  CONFIRMED: 'Lịch đã xác nhận',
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

export function InterviewAttendance(props: Parameters<typeof AttendancePanel>[0]) {
  return <AttendancePanel key={props.interviewId} {...props} />;
}

function AttendancePanel({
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
  const [drafts, setDrafts] = useState<Record<string, { attendance: string; reason: string }>>({});
  const [notice, setNotice] = useState('');
  const [refreshing, setRefreshing] = useState(false);
  const [revision, setRevision] = useState(0);

  useEffect(() => {
    setRefreshing(true);
    const request = new AbortController();
    void apiClient
      .get<AttendanceContext>(base + '/evaluation-context', { signal: request.signal })
      .then(
        (data) => {
          if (!request.signal.aborted) {
            setContext(data);
            setRefreshing(false);
            setError('');
          }
        },
        () => {
          if (!request.signal.aborted) {
            setContext(undefined);
            setRefreshing(false);
            setError('Không thể tải dữ liệu điểm danh. Hãy thử tải lại.');
          }
        },
      );
    return () => request.abort();
  }, [base, revision]);

  const current = context?.id === interviewId ? context : undefined;
  const confirmed = current?.status === 'CONFIRMED';
  const participants = current?.participants ?? [];
  const marked = participants.filter((p) => p.attendance !== 'UNKNOWN').length;
  const interviewers = participants.filter((p) => p.participantRole === 'INTERVIEWER');
  const attended = interviewers.filter((p) => p.attendance === 'ATTENDED');
  const received = attended.filter((p) => p.hasScorecard).length;
  const candidate = participants.find((p) => p.participantRole === 'CANDIDATE');
  const absent =
    candidate?.attendance === 'ABSENT' ||
    (interviewers.length > 0 && interviewers.every((p) => p.attendance === 'ABSENT'));
  const elapsed = current ? Date.parse(current.serverTime) - Date.parse(current.endAt) : -1;
  const delay = 30 * 60 * 1000;
  const canEdit = confirmed && elapsed >= 0 && !refreshing;
  const dirty = Object.keys(drafts).length > 0;
  const ready =
    canEdit &&
    !dirty &&
    marked === participants.length &&
    candidate?.attendance === 'ATTENDED' &&
    attended.length > 0 &&
    received === attended.length;
  const waiting = attended
    .filter((p) => !p.hasScorecard)
    .map((p) => participantNames?.[p.userId] || 'người phỏng vấn');
  function nextStep() {
    if (!current || refreshing) return 'Đang cập nhật điểm danh…';
    if (elapsed < 0) return 'Bạn có thể điểm danh sau khi buổi phỏng vấn kết thúc.';
    if (dirty) return 'Hãy lưu từng dòng đã thay đổi trước khi chốt.';
    if (absent) {
      if (elapsed >= delay) return 'Nhập lý do chốt vắng mặt để kết thúc buổi này.';
      const time = new Date(Date.parse(current.endAt) + delay).toLocaleTimeString('vi-VN', {
        timeZone: 'Asia/Ho_Chi_Minh',
      });
      return 'Có thể chốt vắng mặt từ ' + time + ' (giờ Việt Nam), sau khi kết thúc 30 phút.';
    }
    if (marked < participants.length)
      return 'Chọn và lưu điểm danh riêng cho ứng viên và từng người phỏng vấn.';
    if (waiting.length)
      return (
        'Đang chờ ' + waiting.join(', ') + ' nộp phiếu đánh giá. Chọn “Cập nhật” sau khi đã nộp.'
      );
    if (ready)
      return 'Đã đủ điểm danh và phiếu đánh giá. Sau khi hoàn tất, bạn không thể sửa phiếu.';
    return 'Cần ứng viên và ít nhất một người phỏng vấn tham dự.';
  }

  useEffect(() => {
    if (!confirmed || busy || dirty || !current) return;
    const refresh = () => setRevision((value) => value + 1);
    window.addEventListener('focus', refresh);
    const until = elapsed < 0 ? -elapsed : absent && elapsed < delay ? delay - elapsed : 0;
    const timer =
      until > 0 && until < 2147483647 ? window.setTimeout(refresh, until + 500) : undefined;
    return () => {
      window.removeEventListener('focus', refresh);
      window.clearTimeout(timer);
    };
  }, [confirmed, current, busy, dirty, elapsed, absent]);

  async function mutate(action: () => Promise<unknown>, message: string, userId?: string) {
    setNotice('');
    setBusy(true);
    setError('');
    try {
      await action();
      setRevision((value) => value + 1);
      setNotice(message);
      if (userId)
        setDrafts((prev) => {
          const next = { ...prev };
          delete next[userId];
          return next;
        });
      else onFinalized?.();
    } catch (exception) {
      setError(
        exception instanceof ApiException
          ? exception.status === 409
            ? 'Dữ liệu đã thay đổi hoặc chưa đủ điều kiện chốt. Hãy cập nhật lại.'
            : exception.status === 400
              ? 'Kiểm tra lại thông tin và lý do vắng mặt.'
              : 'Bạn không có quyền hoặc buổi phỏng vấn không còn khả dụng.'
          : 'Không thể cập nhật buổi phỏng vấn.',
      );
    } finally {
      setBusy(false);
    }
  }

  function record(event: FormEvent<HTMLFormElement>, participant: Participant) {
    event.preventDefault();
    const values = new FormData(event.currentTarget);
    const reason = String(values.get('reason') ?? '').trim();
    if (values.get('attendance') === 'ABSENT' && !reason) {
      setError('Hãy nhập lý do vắng mặt trước khi lưu.');
      return;
    }
    void mutate(
      () =>
        apiClient.patch(base + '/attendance', {
          participantId: participant.userId,
          version: participant.version,
          attendance: values.get('attendance'),
          reason,
        }),
      'Đã lưu điểm danh cho ' +
        (participantNames?.[participant.userId] ||
          (participant.participantRole === 'CANDIDATE' ? 'ứng viên' : 'người phỏng vấn')) +
        '.',
      participant.userId,
    );
  }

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
      {notice && (
        <p className="form-success" role="status">
          {notice}
        </p>
      )}
      {!current && !error && <p role="status">Đang tải điểm danh…</p>}
      {error && <p role="alert">{error}</p>}
      {error && !current && (
        <button className="btn" disabled={refreshing} onClick={() => setRevision((v) => v + 1)}>
          Tải lại
        </button>
      )}
      {current && (
        <>
          <div className="attendance-summary">
            <strong>
              Đã điểm danh {marked}/{participants.length}
            </strong>
            <strong>
              {attended.length
                ? 'Đã nhận ' + received + '/' + attended.length + ' phiếu đánh giá'
                : 'Chưa cần phiếu đánh giá'}
            </strong>
            {confirmed && (
              <button
                className="btn sm"
                type="button"
                disabled={busy || refreshing}
                onClick={() => {
                  if (dirty) {
                    setDrafts({});
                    setError('');
                  } else setRevision((v) => v + 1);
                }}
              >
                {dirty ? 'Hủy thay đổi' : refreshing ? 'Đang tải…' : 'Cập nhật'}
              </button>
            )}
          </div>
          {current.participants.map((participant) => {
            const candidate = participant.participantRole === 'CANDIDATE';
            const role = candidate ? 'Ứng viên' : 'Người phỏng vấn';
            const name = participantNames?.[participant.userId] || role;
            const draft = drafts[participant.userId];
            const attendance = draft?.attendance ?? participant.attendance;
            const reason = draft?.reason ?? participant.attendanceReason ?? '';
            function edit(next: string, text: string) {
              setError('');
              setNotice('');
              setDrafts((prev) => {
                const copy = { ...prev };
                if (
                  next === participant.attendance &&
                  text === (participant.attendanceReason ?? '')
                )
                  delete copy[participant.userId];
                else copy[participant.userId] = { attendance: next, reason: text };
                return copy;
              });
            }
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
                    <select
                      name="attendance"
                      value={attendance}
                      disabled={participant.hasScorecard}
                      onChange={(e) =>
                        edit(
                          e.target.value,
                          e.target.value === 'ABSENT' ? (participant.attendanceReason ?? '') : '',
                        )
                      }
                    >
                      <option value="UNKNOWN" disabled>
                        Chưa xác định
                      </option>
                      <option value="ATTENDED">Đã tham dự</option>
                      <option value="ABSENT">Vắng mặt</option>
                    </select>
                  </label>
                  {attendance === 'ABSENT' ? (
                    <label>
                      Lý do vắng
                      <input
                        name="reason"
                        placeholder="Nhập lý do"
                        value={reason}
                        onChange={(e) => edit(attendance, e.target.value)}
                        required
                      />
                    </label>
                  ) : (
                    <span
                      className="attendance-state"
                      data-saved={!draft && participant.attendance !== 'UNKNOWN'}
                    >
                      {draft
                        ? 'Chưa lưu'
                        : participant.attendance === 'UNKNOWN'
                          ? 'Chưa điểm danh'
                          : 'Đã lưu'}
                    </span>
                  )}
                  <button
                    className="btn"
                    type="submit"
                    disabled={!draft || (attendance === 'ABSENT' && !reason.trim())}
                  >
                    Lưu điểm danh
                  </button>
                </fieldset>
              </form>
            );
          })}
          {confirmed && (
            <>
              <p className="attendance-hint" aria-live="polite">
                {nextStep()}
              </p>
              <div className="attendance-actions">
                <button
                  className="btn primary"
                  type="button"
                  disabled={busy || !ready}
                  onClick={() =>
                    void mutate(
                      () => apiClient.post(base + '/complete', { version: current.version }),
                      'Đã hoàn tất phỏng vấn.',
                    )
                  }
                >
                  Hoàn tất phỏng vấn
                </button>
                {absent && (
                  <form
                    onSubmit={(event) => {
                      event.preventDefault();
                      const reason = String(
                        new FormData(event.currentTarget).get('reason') ?? '',
                      ).trim();
                      if (!reason) {
                        setError('Hãy nhập lý do chốt vắng mặt.');
                        return;
                      }
                      void mutate(
                        () =>
                          apiClient.post(base + '/no-show', { version: current.version, reason }),
                        'Đã chốt vắng mặt.',
                      );
                    }}
                  >
                    <fieldset disabled={busy || !canEdit || dirty || elapsed < delay}>
                      <label>
                        Lý do chốt vắng mặt{' '}
                        <input name="reason" placeholder="Nhập lý do" required />
                      </label>
                      <button className="btn danger" type="submit">
                        Chốt vắng mặt
                      </button>
                    </fieldset>
                  </form>
                )}
              </div>
            </>
          )}
        </>
      )}
    </section>
  );
}
