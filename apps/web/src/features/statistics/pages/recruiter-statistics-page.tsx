import { useEffect, useState, type FormEvent } from 'react';
import { useCompanyContext } from '../../companies/context/company-context';
import { ApiException } from '../../../lib/http/api-client';
import { statisticsApi, type RecruitmentFunnel } from '../api/statistics.api';
import { FunnelVisuals } from '../components/funnel-visuals';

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
  const [activePreset, setActivePreset] = useState<number | null>(30);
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
              error instanceof ApiException && error.status === 403
                ? 'Bạn không có quyền xem báo cáo này.'
                : 'Không thể tải số liệu thống kê. Kiểm tra khoảng ngày rồi thử lại.',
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
    setActivePreset(null);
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
        <h1 className="page-title">Thống kê tuyển dụng</h1>
        <p className="page-sub">Chọn doanh nghiệp để xem báo cáo.</p>
      </section>
    );
  }

  return (
    <section
      className="recruiter-statistics-page"
      data-testid="ui25-statistics"
      style={{ maxWidth: 1240, margin: '0 auto' }}
    >
      <div className="page-head">
        <div>
          <h1 className="page-title">Thống kê tuyển dụng</h1>
          <p className="page-sub">
            Theo dõi phễu tuyển dụng, tỷ lệ chuyển đổi và hiệu suất xử lý hồ sơ theo khoảng thời
            gian.
          </p>
        </div>
      </div>

      <fieldset className="stats-filter">
        <legend>Khoảng thời gian</legend>
        <div className="stats-filter-controls">
          <div className="seg">
            {PRESETS.map((days) => (
              <button
                key={days}
                type="button"
                className={`btn sm ${activePreset === days ? 'primary' : ''}`}
                aria-pressed={activePreset === days}
                data-testid={`preset-filter-${days}`}
                onClick={() => {
                  setCustom(false);
                  setRangeError('');
                  setActivePreset(days);
                  setRange(recentRange(days));
                }}
              >
                {days} ngày qua
              </button>
            ))}
          </div>
          <button
            type="button"
            className={`btn sm ${custom ? 'primary' : ''}`}
            data-testid="toggle-custom-range-btn"
            aria-expanded={custom}
            onClick={() => setCustom(!custom)}
          >
            Chọn ngày cụ thể
          </button>
        </div>
      </fieldset>

      {custom && (
        <form
          onSubmit={applyCustomRange}
          data-testid="custom-date-range-form"
          className="custom-range-form"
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
          <button type="submit" className="btn primary sm" data-testid="apply-custom-range-btn">
            Áp dụng bộ lọc
          </button>
        </form>
      )}

      {rangeError && (
        <p role="alert" data-testid="date-range-error-alert" className="stats-alert">
          {rangeError}
        </p>
      )}

      {!current && (
        <div role="status" aria-label="Đang tải số liệu thống kê" aria-busy="true">
          <div className="stat-grid">
            {[0, 1, 2, 3].map((i) => (
              <div className="stat-card glass" key={i}>
                <span className="skeleton skeleton-line" style={{ width: '42%' }} />
                <span className="skeleton skeleton-line skeleton-lg" style={{ width: '58%' }} />
                <span className="skeleton skeleton-line" style={{ width: '72%' }} />
              </div>
            ))}
          </div>
          <div className="dash-grid">
            <div className="panel skeleton-panel" style={{ height: 260 }} />
            <div className="panel skeleton-panel" style={{ height: 260 }} />
          </div>
        </div>
      )}

      {current?.error && (
        <p role="alert" data-testid="statistics-error-alert" className="stats-alert">
          {current.error}
        </p>
      )}

      {data && (
        <>
          <FunnelVisuals data={data} />
          <div className="panel">
            <div className="panel-h">
              <div>
                <h2 className="panel-title">Bảng số liệu chi tiết</h2>
                <p className="panel-sub" data-testid="statistics-asof">
                  Chốt số liệu{' '}
                  {new Date(data.asOf).toLocaleString('vi-VN', { timeZone: 'Asia/Ho_Chi_Minh' })}
                </p>
              </div>
              {data.publishedJobs !== undefined && (
                <span className="pill" style={{ ['--c' as string]: 'var(--blue)' }}>
                  Tin đã công bố <b style={{ marginLeft: 4 }}>{data.publishedJobs}</b>
                </span>
              )}
            </div>
            <div className="table-wrapper">
              <table data-testid="statistics-html-table" className="stats-table">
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
            </div>
            {data.submitted === 0 && (
              <p style={{ marginTop: 12, fontSize: 13, color: 'var(--muted)' }}>
                Không có hồ sơ trong khoảng đã chọn. Tỷ lệ chưa xác định.
              </p>
            )}
          </div>
        </>
      )}
    </section>
  );
}
