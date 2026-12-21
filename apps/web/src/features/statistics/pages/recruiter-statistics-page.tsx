import { useEffect, useState, type FormEvent } from 'react';
import { useCompanyContext } from '../../companies/context/company-context';
import { ApiException } from '../../../lib/http/api-client';
import { statisticsApi, type RecruitmentFunnel } from '../api/statistics.api';

const DAY_MS = 86_400_000;
const PRESETS = [7, 30, 90, 365];
const STAGE_LABELS: Record<string, string> = {
  SUBMITTED: '1. Đã nộp hồ sơ (Submitted)',
  SCREENING: 'Sàng lọc',
  SHORTLISTED: 'Danh sách rút gọn',
  INTERVIEW_SCHEDULED: 'Đã xếp lịch phỏng vấn',
  INTERVIEWED: 'Đã phỏng vấn',
  HIRED: '4. Trúng tuyển chính thức (Hired)',
  REJECTED: 'Từ chối',
  WITHDRAWN: 'Rút hồ sơ',
};

function recentRange(days: number) {
  const to = Date.now();
  return { from: new Date(to - days * DAY_MS).toISOString(), to: new Date(to).toISOString() };
}

function rateText(rate: number | null) {
  return rate === null ? '—' : `${rate.toFixed(1)}%`;
}

export function RecruiterStatisticsPage() {
  const { currentCompanyId } = useCompanyContext();
  const [range, setRange] = useState(() => recentRange(30));
  const [custom, setCustom] = useState(false);
  const [fromDate, setFromDate] = useState('');
  const [toDate, setToDate] = useState('');
  const [rangeError, setRangeError] = useState('');
  const [loaded, setLoaded] = useState<{
    companyId: string;
    range: typeof range;
    data?: RecruitmentFunnel;
    error?: string;
  }>();

  useEffect(() => {
    if (!currentCompanyId) return;
    const controller = new AbortController();
    void statisticsApi.getRecruitmentFunnel(currentCompanyId, range, controller.signal).then(
      (data) => {
        if (!controller.signal.aborted) setLoaded({ companyId: currentCompanyId, range, data });
      },
      (error: unknown) => {
        if (!controller.signal.aborted)
          setLoaded({
            companyId: currentCompanyId,
            range,
            error:
              error instanceof ApiException ? error.message : 'Không thể tải số liệu thống kê.',
          });
      },
    );
    return () => controller.abort();
  }, [currentCompanyId, range]);

  function applyCustomRange(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const from = `${fromDate}T00:00:00+07:00`;
    const to = `${toDate}T00:00:00+07:00`;
    const duration = Date.parse(to) - Date.parse(from);
    if (!Number.isFinite(duration) || duration <= 0) {
      setRangeError('Ngày kết thúc phải sau ngày bắt đầu.');
      return;
    }
    if (duration > 366 * DAY_MS) {
      setRangeError('Khoảng thời gian thống kê tối đa không được vượt quá 366 ngày.');
      return;
    }
    setRangeError('');
    setRange({ from, to });
  }

  const current =
    loaded?.companyId === currentCompanyId && loaded?.range === range ? loaded : undefined;
  const data = current?.data;
  const stages =
    data?.stages ??
    (data
      ? [
          {
            status: 'SCREENING',
            count: data.screening,
            rate: data.submitted ? (100 * data.screening) / data.submitted : null,
          },
          {
            status: 'INTERVIEWED',
            count: data.interviewed,
            rate: data.submitted ? (100 * data.interviewed) / data.submitted : null,
          },
          { status: 'HIRED', count: data.hired, rate: data.rates.overallHiredRate },
          {
            status: 'REJECTED',
            count: data.rejected,
            rate: data.submitted ? (100 * data.rejected) / data.submitted : null,
          },
        ]
      : []);

  if (!currentCompanyId) {
    return (
      <section data-testid="ui25-statistics">
        <h1>Thống kê Tuyển dụng (UI25)</h1>
        <p>Chọn doanh nghiệp để xem báo cáo.</p>
      </section>
    );
  }

  return (
    <section
      className="recruiter-statistics-page"
      data-testid={current ? 'ui25-statistics' : undefined}
      style={{ maxWidth: 1240, margin: '0 auto', padding: '1.5rem' }}
    >
      <h1>Thống kê Tuyển dụng (UI25)</h1>
      <fieldset style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'center' }}>
        <legend>Khoảng thời gian</legend>
        {PRESETS.map((days) => (
          <button
            key={days}
            type="button"
            data-testid={`preset-filter-${days}`}
            onClick={() => {
              setCustom(false);
              setRangeError('');
              setRange(recentRange(days));
            }}
          >
            {days} ngày qua
          </button>
        ))}
        <button
          type="button"
          data-testid="toggle-custom-range-btn"
          aria-expanded={custom}
          onClick={() => setCustom(!custom)}
        >
          Chọn ngày cụ thể
        </button>
      </fieldset>
      {custom && (
        <form
          onSubmit={applyCustomRange}
          data-testid="custom-date-range-form"
          style={{
            display: 'flex',
            alignItems: 'end',
            flexWrap: 'wrap',
            gap: '1rem',
            marginBlock: '1rem',
          }}
        >
          <label>
            Từ ngày{' '}
            <input
              type="date"
              required
              value={fromDate}
              data-testid="custom-start-date-input"
              onChange={(event) => setFromDate(event.target.value)}
            />
          </label>
          <label>
            Đến trước ngày{' '}
            <input
              type="date"
              required
              value={toDate}
              data-testid="custom-end-date-input"
              onChange={(event) => setToDate(event.target.value)}
            />
          </label>
          <button type="submit" data-testid="apply-custom-range-btn">
            Áp dụng bộ lọc
          </button>
        </form>
      )}
      {rangeError && (
        <p role="alert" data-testid="date-range-error-alert">
          {rangeError}
        </p>
      )}
      {!current && <p role="status">Đang tải số liệu thống kê…</p>}
      {current?.error && (
        <p role="alert" data-testid="statistics-error-alert">
          {current.error}
        </p>
      )}
      {data && (
        <div className="card" style={{ padding: '1.25rem', marginTop: '1rem', overflowX: 'auto' }}>
          <p data-testid="statistics-asof">
            Chốt số liệu{' '}
            {new Date(data.asOf).toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' })}
          </p>
          {data.publishedJobs !== undefined && (
            <p>
              Tin đã công bố <strong>{data.publishedJobs}</strong>
            </p>
          )}
          <table data-testid="statistics-html-table" style={{ width: '100%', textAlign: 'left' }}>
            <caption>Hồ sơ theo từng mốc tuyển dụng</caption>
            <thead>
              <tr>
                <th scope="col">Giai đoạn</th>
                <th scope="col">Số hồ sơ</th>
                <th scope="col">Tỷ lệ trên tổng số đã nộp</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <th scope="row">{STAGE_LABELS.SUBMITTED}</th>
                <td data-testid="count-submitted">{data.submitted}</td>
                <td>{data.submitted ? '100.0%' : '—'}</td>
              </tr>
              {stages.map((stage) => (
                <tr key={stage.status}>
                  <th scope="row">{STAGE_LABELS[stage.status] ?? stage.status}</th>
                  <td data-testid={`count-${stage.status.toLowerCase()}`}>{stage.count}</td>
                  <td data-testid={stage.status === 'HIRED' ? 'overall-hired-rate' : undefined}>
                    {rateText(stage.rate)}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          {data.submitted === 0 && <p>Không có hồ sơ trong khoảng đã chọn. Tỷ lệ chưa xác định.</p>}
        </div>
      )}
    </section>
  );
}
