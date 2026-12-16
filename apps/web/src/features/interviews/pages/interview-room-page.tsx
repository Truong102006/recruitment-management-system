import { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { interviewsApi, type InterviewRoomGrant } from '../api/interviews.api';

export function InterviewRoomPage() {
  const { id } = useParams<{ id: string }>();
  const [attempt, setAttempt] = useState(0);
  const [grant, setGrant] = useState<InterviewRoomGrant>();
  const [error, setError] = useState('');

  useEffect(() => {
    if (!id) return;
    let current = true;
    void interviewsApi.getRoomToken(id).then(
      (result) => {
        if (current) setGrant(result);
      },
      (cause: unknown) => {
        if (current)
          setError(cause instanceof Error ? cause.message : 'Không thể vào phòng phỏng vấn.');
      },
    );
    return () => {
      current = false;
    };
  }, [id, attempt]);

  const retry = () => {
    setGrant(undefined);
    setError('');
    setAttempt((value) => value + 1);
  };
  const href = id ? `/interviews/${id}` : '/interviews';
  const validRoom = grant && /^[a-z\d][a-z\d.-]*(?::\d+)?$/i.test(grant.domain) && grant.roomName;
  const roomUrl = validRoom
    ? `https://${grant.domain}/${encodeURIComponent(grant.roomName)}?jwt=${encodeURIComponent(grant.token)}`
    : undefined;

  return (
    <main
      data-testid="ui15-interview-room"
      style={{ minHeight: '100vh', background: 'var(--surface)', padding: '1rem' }}
    >
      <header
        style={{
          display: 'flex',
          justifyContent: 'space-between',
          alignItems: 'center',
          gap: '1rem',
        }}
      >
        <h1>Phòng phỏng vấn Jitsi</h1>
        <Link to={href} data-testid="leave-room-btn">
          Rời phòng họp
        </Link>
      </header>
      {error || (grant && !roomUrl) ? (
        <div role="alert" data-testid="ui15-interview-room-error">
          <p>{error || 'Cấu hình phòng phỏng vấn không hợp lệ.'}</p>
          <button type="button" onClick={retry}>
            Thử kết nối lại
          </button>
        </div>
      ) : roomUrl ? (
        <>
          <iframe
            title="Phòng phỏng vấn Jitsi"
            src={roomUrl}
            allow="camera; microphone; display-capture; fullscreen; autoplay"
            referrerPolicy="no-referrer"
            allowFullScreen
            style={{ width: '100%', minHeight: '70vh', border: 0 }}
          />
          <p>
            Nếu mic hoặc camera bị chặn, cấp quyền cho phòng Jitsi trong trình duyệt rồi thử kết nối
            lại.
          </p>
          <button type="button" onClick={retry}>
            Thử kết nối lại
          </button>
        </>
      ) : (
        <p role="status">Đang xin quyền vào phòng phỏng vấn…</p>
      )}
    </main>
  );
}
