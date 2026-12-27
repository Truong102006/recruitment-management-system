import '../evaluations/interview-forms.css';
import { useState, type FormEvent } from 'react';
import { apiClient, ApiException } from '../../lib/http/api-client';

interface ResultInput {
  version: number;
  result: 'HIRED' | 'REJECTED';
  publicMessage: string;
  internalReason?: string;
}

interface PublicResult {
  applicationId: string;
  status: 'HIRED' | 'REJECTED';
  version: number;
  resultPublishedAt: string;
}

export function ResultPublication({
  applicationId,
  version,
  onPublished,
}: {
  applicationId: string;
  version: number;
  onPublished: (result: PublicResult) => void;
}) {
  const endpoint = `/applications/${encodeURIComponent(applicationId)}/result`;
  const [result, setResult] = useState<ResultInput['result']>('HIRED');
  const [preview, setPreview] = useState<{
    input: ResultInput;
    publicMessage: string;
    key: string;
    endpoint: string;
  }>();
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [published, setPublished] = useState(false);
  const current =
    preview?.input.version === version && preview.endpoint === endpoint ? preview : undefined;

  async function previewResult(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    const input: ResultInput = {
      version,
      result,
      publicMessage: String(form.get('publicMessage') ?? ''),
      ...(result === 'REJECTED'
        ? { internalReason: String(form.get('internalReason') ?? '') }
        : {}),
    };
    setBusy(true);
    setError('');
    try {
      const next = await apiClient.post<{ publicMessage: string }>(endpoint + '/preview', input);
      setPreview({ input, publicMessage: next.publicMessage, key: crypto.randomUUID(), endpoint });
    } catch (exception) {
      setError(
        exception instanceof ApiException ? exception.message : 'Không thể xem trước kết quả.',
      );
    } finally {
      setBusy(false);
    }
  }

  async function publish() {
    if (!current) return;
    setBusy(true);
    setError('');
    try {
      const response = await apiClient.post<PublicResult>(endpoint, current.input, {
        idempotencyKey: current.key,
      });
      setPreview(undefined);
      setPublished(true);
      onPublished(response);
    } catch (exception) {
      setError(
        exception instanceof ApiException ? exception.message : 'Không thể công bố kết quả.',
      );
    } finally {
      setBusy(false);
    }
  }

  return (
    <section className="interview-form">
      <h2>Công bố kết quả tuyển dụng</h2>
      {error && <p role="alert">{error}</p>}
      {published && <p role="status">Đã công bố kết quả.</p>}
      <form onChange={() => setPreview(undefined)} onSubmit={(event) => void previewResult(event)}>
        <fieldset disabled={busy || published}>
          <label>
            Kết quả
            <select
              value={result}
              onChange={(event) => setResult(event.target.value === 'HIRED' ? 'HIRED' : 'REJECTED')}
            >
              <option value="HIRED">Trúng tuyển</option>
              <option value="REJECTED">Từ chối</option>
            </select>
          </label>
          <label>
            Thông điệp công khai <textarea rows={3} name="publicMessage" required />
          </label>
          {result === 'REJECTED' && (
            <label>
              Lý do nội bộ <textarea rows={3} name="internalReason" required />
            </label>
          )}
          <button className="btn" type="submit">
            Xem trước kết quả
          </button>
        </fieldset>
      </form>
      {current && (
        <section className="result-preview" aria-label="Nội dung ứng viên sẽ nhận">
          <strong>Nội dung ứng viên sẽ nhận</strong>
          <p>{current.publicMessage}</p>
          <button
            className="btn primary"
            type="button"
            disabled={busy}
            onClick={() => void publish()}
          >
            Công bố kết quả
          </button>
        </section>
      )}
    </section>
  );
}
