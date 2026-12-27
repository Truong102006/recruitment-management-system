import './interview-forms.css';
import { useEffect, useState, type FormEvent } from 'react';
import { apiClient, ApiException } from '../../lib/http/api-client';

interface Scorecard {
  technicalScore: number;
  communicationScore: number;
  fitScore: number;
  recommendation: 'HIRE' | 'HOLD' | 'REJECT';
  note: string;
  version: number;
}

export function EvaluationScorecard({ interviewId }: { interviewId: string }) {
  const endpoint = `/interviews/${encodeURIComponent(interviewId)}/evaluation`;
  const [response, setResponse] = useState<{
    interviewId: string;
    editable: boolean;
    scorecard: Scorecard | null;
  }>();
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);

  useEffect(() => {
    const controller = new AbortController();
    void apiClient
      .get<{ editable: boolean; scorecard: Scorecard | null }>(endpoint, {
        signal: controller.signal,
      })
      .then(
        (data) => {
          if (!controller.signal.aborted) setResponse({ ...data, interviewId });
        },
        () => {
          if (!controller.signal.aborted) setError('Không thể tải phiếu đánh giá.');
        },
      );
    return () => controller.abort();
  }, [endpoint, interviewId]);

  const current = response?.interviewId === interviewId ? response : undefined;
  const scorecard = current?.scorecard;
  async function save(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setSaving(true);
    setSaved(false);
    setError('');
    try {
      const data = await apiClient.put<Scorecard>(endpoint, {
        technicalScore: Number(form.get('technicalScore')),
        communicationScore: Number(form.get('communicationScore')),
        fitScore: Number(form.get('fitScore')),
        recommendation: form.get('recommendation'),
        note: form.get('note'),
        ...(scorecard ? { version: scorecard.version } : {}),
      });
      setResponse({ interviewId, scorecard: data, editable: true });
      setSaved(true);
    } catch (exception) {
      setError(
        exception instanceof ApiException && exception.status === 409
          ? 'Phiếu đã thay đổi hoặc buổi phỏng vấn đã chốt. Vui lòng tải lại trang.'
          : 'Không thể lưu phiếu. Kiểm tra điểm từ 1 đến 5 và nhận xét nội bộ.',
      );
    } finally {
      setSaving(false);
    }
  }

  return (
    <section className="interview-form">
      <h2>Phiếu đánh giá phỏng vấn</h2>
      {error && <p role="alert">{error}</p>}
      {saved && (
        <p className="form-success" role="status">
          Đã lưu phiếu đánh giá.
        </p>
      )}
      {!current && !error && <p role="status">Đang tải phiếu đánh giá…</p>}
      {current && (
        <form
          onChange={() => {
            setSaved(false);
            setError('');
          }}
          onSubmit={(event) => void save(event)}
          key={interviewId + ':' + (scorecard?.version ?? 'new')}
        >
          {!current.editable && <p>Phiếu hiện không thể chỉnh sửa.</p>}
          <fieldset className="score-fields" disabled={!current.editable || saving}>
            <legend>Đánh giá nội bộ · Chấm từng tiêu chí từ 1 đến 5 điểm</legend>
            <label>
              Kỹ thuật{' '}
              <input
                name="technicalScore"
                type="number"
                min={1}
                max={5}
                step={1}
                defaultValue={scorecard?.technicalScore}
                required
              />
            </label>
            <label>
              Giao tiếp{' '}
              <input
                name="communicationScore"
                type="number"
                min={1}
                max={5}
                step={1}
                defaultValue={scorecard?.communicationScore}
                required
              />
            </label>
            <label>
              Phù hợp{' '}
              <input
                name="fitScore"
                type="number"
                min={1}
                max={5}
                step={1}
                defaultValue={scorecard?.fitScore}
                required
              />
            </label>
            <label>
              Khuyến nghị
              <select name="recommendation" defaultValue={scorecard?.recommendation ?? 'HOLD'}>
                <option value="HIRE">Tuyển</option>
                <option value="HOLD">Cân nhắc</option>
                <option value="REJECT">Từ chối</option>
              </select>
            </label>
            <label className="score-note">
              Nhận xét nội bộ{' '}
              <textarea
                rows={4}
                placeholder="Ghi nhận điểm mạnh và những điểm cần cải thiện"
                name="note"
                defaultValue={scorecard?.note}
                required
              />
            </label>
            <button className="btn primary" type="submit">
              {saving ? 'Đang lưu…' : 'Lưu phiếu đánh giá'}
            </button>
          </fieldset>
        </form>
      )}
    </section>
  );
}
