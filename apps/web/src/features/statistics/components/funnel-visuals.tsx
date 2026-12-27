import { RollingNumber } from '../../../components/ui/rolling-number';
import type { RecruitmentFunnel } from '../api/statistics.api';

const DONUT_R = 54;
const DONUT_C = 2 * Math.PI * DONUT_R;

function pct(part: number, total: number): number | null {
  return total > 0 ? (100 * part) / total : null;
}

function rateText(rate: number | null): string {
  return rate === null ? '—' : `${rate.toFixed(1)}%`;
}

function rateWidth(rate: number | null): number {
  return rate === null ? 0 : Math.max(0, Math.min(100, rate));
}

interface FunnelVisualsProps {
  data: RecruitmentFunnel;
}

export function FunnelVisuals({ data }: FunnelVisualsProps) {
  const toScreening = pct(data.screening, data.submitted);
  const toInterviewed = pct(data.interviewed, data.submitted);
  const toHired = data.rates.overallHiredRate ?? pct(data.hired, data.submitted);
  const screeningToInterviewed = pct(data.interviewed, data.screening);
  const interviewedToHired = pct(data.hired, data.interviewed);

  const bars = [
    { label: 'Đã nộp', value: data.submitted, tone: 'hi' },
    { label: 'Sàng lọc', value: data.screening, tone: '' },
    { label: 'Phỏng vấn', value: data.interviewed, tone: '' },
    { label: 'Trúng tuyển', value: data.hired, tone: '' },
    { label: 'Từ chối', value: data.rejected, tone: 'muted' },
  ];
  const maxBar = Math.max(1, ...bars.map((bar) => bar.value));

  const inProgress = Math.max(0, data.submitted - data.hired - data.rejected);
  const donutSegments = [
    { label: 'Đã tuyển dụng', value: data.hired, color: 'var(--green)' },
    { label: 'Đang xử lý', value: inProgress, color: 'var(--blue)' },
    { label: 'Từ chối', value: data.rejected, color: 'var(--red)' },
  ];
  let offsetAcc = 0;
  const donutArcs = donutSegments.map((segment) => {
    const fraction = data.submitted > 0 ? segment.value / data.submitted : 0;
    const length = fraction * DONUT_C;
    const arc = {
      ...segment,
      dasharray: `${length} ${DONUT_C - length}`,
      dashoffset: -offsetAcc,
    };
    offsetAcc += length;
    return arc;
  });

  const summary =
    data.submitted > 0
      ? `Tỷ lệ trúng tuyển chung đạt ${rateText(toHired)} trên ${data.submitted} hồ sơ đã nộp — ${data.hired} hồ sơ đã tuyển dụng thành công.`
      : 'Chưa có hồ sơ trong khoảng đã chọn. Hãy thử mở rộng khoảng thời gian để xem số liệu.';

  return (
    <>
      <div className="stat-grid">
        <div className="stat-card glass restorff stagger-in" style={{ ['--i' as string]: 0 }}>
          <div className="stat-top">
            <span className="stat-label">Hồ sơ đã nộp</span>
            <span className="stat-icon" aria-hidden="true">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M4 6h16M4 12h16M4 18h10" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value"><RollingNumber value={data.submitted} /></span>
            {data.submitted > 0 && <span className="stat-delta flat">100%</span>}
          </div>
          <div className="stat-foot">Tổng hồ sơ trong khoảng đã chọn</div>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 1 }}>
          <div className="stat-top">
            <span className="stat-label">Đã sàng lọc</span>
            <span className="stat-icon" aria-hidden="true" style={{ background: 'var(--p2b)', color: 'var(--p2f)' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M3 5h18l-7 8v5l-4 2v-7L3 5z" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value"><RollingNumber value={data.screening} /></span>
            <span className={`stat-delta ${toScreening === null ? 'flat' : 'up'}`}>{rateText(toScreening)}</span>
          </div>
          <div className="stat-foot">Trên tổng hồ sơ đã nộp</div>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 2 }}>
          <div className="stat-top">
            <span className="stat-label">Đã phỏng vấn</span>
            <span className="stat-icon" aria-hidden="true" style={{ background: 'var(--p3b)', color: 'var(--p3f)' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <rect x="3" y="5" width="18" height="14" rx="3" />
                <path d="M8 10h8M8 14h5" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value"><RollingNumber value={data.interviewed} /></span>
            <span className={`stat-delta ${toInterviewed === null ? 'flat' : 'up'}`}>{rateText(toInterviewed)}</span>
          </div>
          <div className="stat-foot">Trên tổng hồ sơ đã nộp</div>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 3 }}>
          <div className="stat-top">
            <span className="stat-label">Trúng tuyển</span>
            <span className="stat-icon" aria-hidden="true" style={{ background: 'var(--p2b)', color: 'var(--p2f)' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="12" cy="12" r="9" />
                <path d="M8 12.5l2.6 2.6L16 9.5" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value"><RollingNumber value={data.hired} /></span>
            <span className={`stat-delta ${toHired === null ? 'flat' : 'up'}`}>{rateText(toHired)}</span>
          </div>
          <div className="stat-foot">Tỷ lệ trúng tuyển chung</div>
        </div>
      </div>

      <div className="dash-grid">
        <div className="dash-stack">
          <div className="panel">
            <div className="panel-h">
              <div>
                <h2 className="panel-title">Tiến độ tuyển dụng</h2>
                <p className="panel-sub">Số lượng hồ sơ theo từng mốc trong khoảng đã chọn</p>
              </div>
              <span className="pill" style={{ ['--c' as string]: 'var(--blue)' }}>
                {data.submitted} hồ sơ
              </span>
            </div>
            <div className="bar-chart" role="img" aria-label="Biểu đồ tiến độ tuyển dụng theo giai đoạn">
              {bars.map((bar, index) => {
                const heightPct = bar.value > 0 ? Math.max(8, Math.round((bar.value / maxBar) * 100)) : 3;
                return (
                  <div
                    key={bar.label}
                    className="bar-col stagger-in"
                    style={{ ['--i' as string]: index }}
                    title={`${bar.label}: ${bar.value}`}
                  >
                    <span className="bar-value">{bar.value}</span>
                    <div className="bar-track">
                      <div className={`bar-fill ${bar.tone}`} style={{ height: `${heightPct}%` }} />
                    </div>
                    <span className="bar-label">{bar.label}</span>
                  </div>
                );
              })}
            </div>
          </div>

          <div className="ai-banner glass">
            <p>
              <span className="tag">Tóm tắt</span> {summary}
            </p>
          </div>
        </div>

        <div className="dash-stack">
          <div className="panel">
            <div className="panel-h">
              <div>
                <h2 className="panel-title">Trạng thái hồ sơ</h2>
                <p className="panel-sub">Phân bổ hồ sơ theo kết quả xử lý</p>
              </div>
            </div>
            <div className="donut-wrap">
              <div className="donut">
                <svg viewBox="0 0 140 140" role="img" aria-label="Biểu đồ trạng thái hồ sơ">
                  <circle cx="70" cy="70" r={DONUT_R} fill="none" stroke="var(--track)" strokeWidth="16" />
                  {donutArcs
                    .filter((arc) => arc.value > 0)
                    .map((arc) => (
                      <circle
                        key={arc.label}
                        cx="70"
                        cy="70"
                        r={DONUT_R}
                        fill="none"
                        stroke={arc.color}
                        strokeWidth="16"
                        strokeDasharray={arc.dasharray}
                        strokeDashoffset={arc.dashoffset}
                      />
                    ))}
                </svg>
                <div className="donut-center">
                  <b><RollingNumber value={data.submitted} /></b>
                  <span>Tổng hồ sơ</span>
                </div>
              </div>
              <div className="donut-legend">
                {donutSegments.map((segment, index) => (
                  <div
                    key={segment.label}
                    className="legend-row stagger-in"
                    style={{ ['--i' as string]: index + 4 }}
                  >
                    <span className="legend-dot" style={{ background: segment.color }} />
                    <span>{segment.label}</span>
                    <b><RollingNumber value={segment.value} /></b>
                  </div>
                ))}
              </div>
            </div>
          </div>

          <div className="panel">
            <div className="panel-h">
              <div>
                <h2 className="panel-title">Tỷ lệ chuyển đổi</h2>
                <p className="panel-sub">Hiệu suất từng bước trong phễu tuyển dụng</p>
              </div>
            </div>
            <div>
              <div className="rate-row stagger-in" style={{ ['--i' as string]: 0 }}>
                <span>Đã nộp → Sàng lọc</span>
                <div className="rate-track">
                  <div className="rate-fill" style={{ width: `${rateWidth(toScreening)}%` }} />
                </div>
                <b>{rateText(toScreening)}</b>
              </div>
              <div className="rate-row stagger-in" style={{ ['--i' as string]: 1 }}>
                <span>Sàng lọc → Phỏng vấn</span>
                <div className="rate-track">
                  <div className="rate-fill" style={{ width: `${rateWidth(screeningToInterviewed)}%` }} />
                </div>
                <b>{rateText(screeningToInterviewed)}</b>
              </div>
              <div className="rate-row stagger-in" style={{ ['--i' as string]: 2 }}>
                <span>Phỏng vấn → Trúng tuyển</span>
                <div className="rate-track">
                  <div className="rate-fill" style={{ width: `${rateWidth(interviewedToHired)}%` }} />
                </div>
                <b>{rateText(interviewedToHired)}</b>
              </div>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
