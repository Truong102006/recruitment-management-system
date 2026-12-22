import React, { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router-dom';
import { useAuthContext } from '../auth/context/auth-context';
import { useCompanyContext } from '../companies/context/company-context';
import { statisticsApi, type RecruitmentFunnel } from '../statistics/api/statistics.api';
import {
  recruiterJobsApi,
  type CompanyJobsResponse,
} from '../jobs/recruiter/api/recruiter-jobs.api';
import {
  applicationsApi,
  type CompanyApplicationsResponse,
} from '../applications/api/applications.api';
import { interviewsApi, type InterviewItem } from '../interviews/api/interviews.api';
import { StatusBadge } from '../../components/ui/status-badge';
import { RollingNumber } from '../../components/ui/rolling-number';

const DAY_MS = 86_400_000;
const AVATAR_TONES = ['p0', 'p1', 'p2', 'p3', 'p4'];
const WEEK_SHORT = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];

interface DashboardState {
  loading: boolean;
  funnel: RecruitmentFunnel | null;
  jobs: CompanyJobsResponse | null;
  applications: CompanyApplicationsResponse | null;
  interviews: InterviewItem[];
}

function initialsOf(name: string): string {
  return (
    name
      .trim()
      .split(/\s+/)
      .slice(-2)
      .map((word) => word[0])
      .join('') || '?'
  ).toUpperCase();
}

function greetingForNow(): string {
  const hour = new Date().getHours();
  if (hour < 12) return 'Chào buổi sáng';
  if (hour < 18) return 'Chào buổi chiều';
  return 'Chào buổi tối';
}

function formatDateTime(iso: string): string {
  const date = new Date(iso);
  if (Number.isNaN(date.getTime())) return '—';
  return date.toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
}

export const RecruiterDashboardPage: React.FC = () => {
  const { session } = useAuthContext();
  const { currentCompanyId, currentCompany } = useCompanyContext();

  const [state, setState] = useState<DashboardState>({
    loading: true,
    funnel: null,
    jobs: null,
    applications: null,
    interviews: [],
  });

  useEffect(() => {
    if (!currentCompanyId) {
      setState({ loading: false, funnel: null, jobs: null, applications: null, interviews: [] });
      return;
    }
    let cancelled = false;
    const controller = new AbortController();
    const to = new Date();
    const from = new Date(to.getTime() - 30 * DAY_MS);

    void Promise.allSettled([
      statisticsApi.getRecruitmentFunnel(
        currentCompanyId,
        { from: from.toISOString(), to: to.toISOString() },
        controller.signal,
      ),
      recruiterJobsApi.getCompanyJobs(currentCompanyId, { page: 1, pageSize: 50 }),
      applicationsApi.getCompanyApplications(currentCompanyId, { page: 1, pageSize: 6 }),
      interviewsApi.getInterviews({ companyId: currentCompanyId }),
    ]).then(([funnelRes, jobsRes, appsRes, interviewsRes]) => {
      if (cancelled) return;
      setState({
        loading: false,
        funnel: funnelRes.status === 'fulfilled' ? funnelRes.value : null,
        jobs: jobsRes.status === 'fulfilled' ? jobsRes.value : null,
        applications: appsRes.status === 'fulfilled' ? appsRes.value : null,
        interviews: interviewsRes.status === 'fulfilled' ? interviewsRes.value : [],
      });
    });

    return () => {
      cancelled = true;
      controller.abort();
    };
  }, [currentCompanyId]);

  const { loading, funnel, jobs, applications, interviews } = state;

  const firstName = (session?.fullName || 'bạn').trim().split(/\s+/).slice(-1)[0] ?? 'bạn';

  const publishedJobs =
    funnel?.publishedJobs ??
    jobs?.data.filter((job) => job.status === 'PUBLISHED').length ??
    0;

  const rates = funnel?.rates as
    | { overallHiredRate: number | null; submittedToScreening?: number; screeningToInterviewed?: number; interviewedToHired?: number }
    | undefined;
  const hiredRate = rates?.overallHiredRate;
  const conversion = [
    { label: 'Đã nộp → Sàng lọc', value: rates?.submittedToScreening },
    { label: 'Sàng lọc → Phỏng vấn', value: rates?.screeningToInterviewed },
    { label: 'Phỏng vấn → Trúng tuyển', value: rates?.interviewedToHired },
  ].filter((item) => typeof item.value === 'number' && Number.isFinite(item.value));

  const progress = useMemo(
    () => [
      { label: 'Đã nộp', count: funnel?.submitted ?? 0, cls: '' },
      { label: 'Sàng lọc', count: funnel?.screening ?? 0, cls: '' },
      { label: 'Phỏng vấn', count: funnel?.interviewed ?? 0, cls: '' },
      { label: 'Trúng tuyển', count: funnel?.hired ?? 0, cls: 'hi' },
      { label: 'Từ chối', count: funnel?.rejected ?? 0, cls: 'muted' },
    ],
    [funnel],
  );
  const progressMax = Math.max(1, ...progress.map((item) => item.count));

  const statusTotal = funnel?.submitted ?? 0;
  const hiredCount = funnel?.hired ?? 0;
  const rejectedCount = funnel?.rejected ?? 0;
  const inProgressCount = Math.max(statusTotal - hiredCount - rejectedCount, 0);
  const donutSegments = [
    { label: 'Đã tuyển dụng', count: hiredCount, color: 'var(--green)' },
    { label: 'Đang xử lý', count: inProgressCount, color: 'var(--blue)' },
    { label: 'Từ chối', count: rejectedCount, color: 'var(--red)' },
  ];
  const DONUT_R = 54;
  const DONUT_C = 2 * Math.PI * DONUT_R;
  let donutOffset = 0;

  const recentApplications = applications?.data.slice(0, 5) ?? [];

  const upcomingInterviews = useMemo(() => {
    const now = Date.now();
    return [...interviews]
      .filter((item) => item.startAt && Date.parse(item.startAt) >= now - 12 * 3600 * 1000)
      .sort((a, b) => Date.parse(a.startAt) - Date.parse(b.startAt))
      .slice(0, 4);
  }, [interviews]);

  const weekDays = useMemo(() => {
    const today = new Date();
    const dayIdx = (today.getDay() + 6) % 7; // Monday = 0
    const monday = new Date(today.getFullYear(), today.getMonth(), today.getDate() - dayIdx);
    return WEEK_SHORT.map((label, index) => {
      const d = new Date(monday);
      d.setDate(monday.getDate() + index);
      const isToday = d.toDateString() === today.toDateString();
      const hasEvent = upcomingInterviews.some(
        (item) => new Date(item.startAt).toDateString() === d.toDateString(),
      );
      return { label, date: d.getDate(), isToday, hasEvent };
    });
  }, [upcomingInterviews]);

  return (
    <section data-testid="recruiter-dashboard" style={{ paddingBottom: '8px' }}>
      {/* Greeting */}
      <div className="page-head" style={{ marginBottom: '18px' }}>
        <div>
          <h1 className="page-title" style={{ fontSize: '27px' }}>
            {greetingForNow()}, {firstName} <span aria-hidden="true">👋</span>
          </h1>
          <p className="page-sub">
            Đây là tổng quan tuyển dụng của {currentCompany?.name ?? 'doanh nghiệp'} trong 30 ngày qua.
          </p>
        </div>
        <Link to="/recruiter/jobs/new" className="btn primary">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          Tạo tin mới
        </Link>
      </div>

      {/* Stat cards */}
      <div className="stat-grid">
        <div className="stat-card glass restorff stagger-in" style={{ ['--i' as string]: 0 }}>
          <div className="stat-top">
            <span className="stat-label">Tin đang tuyển</span>
            <span className="stat-icon">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
                <rect x="3" y="7" width="18" height="13" rx="3" />
                <path d="M9 7V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V7M3 12h18" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value">{loading ? '…' : <RollingNumber value={publishedJobs} />}</span>
          </div>
          <span className="stat-foot">
            {jobs ? `Tổng ${jobs.meta.total} tin tuyển dụng` : 'Tin đã công bố trong kỳ'}
          </span>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 1 }}>
          <div className="stat-top">
            <span className="stat-label">Hồ sơ ứng tuyển</span>
            <span className="stat-icon" style={{ background: '#efeaff', color: '#6b46c1' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
                <circle cx="9" cy="8" r="3.2" />
                <path d="M3 20c0-3.3 2.7-6 6-6s6 2.7 6 6M16 5.2a3.2 3.2 0 010 6M18 14.3c1.8.8 3 2.6 3 4.7" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value">{loading || !funnel ? '—' : <RollingNumber value={funnel.submitted} />}</span>
            {funnel && funnel.screening > 0 && (
              <span className="stat-delta up">{funnel.screening} đã sàng lọc</span>
            )}
          </div>
          <span className="stat-foot">Hồ sơ đã nộp trong 30 ngày qua</span>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 2 }}>
          <div className="stat-top">
            <span className="stat-label">Đã phỏng vấn</span>
            <span className="stat-icon" style={{ background: '#fff4e5', color: '#c4580c' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
                <rect x="3" y="5" width="18" height="16" rx="3" />
                <path d="M3 10h18M8 3v4M16 3v4" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value">{loading || !funnel ? '—' : <RollingNumber value={funnel.interviewed} />}</span>
          </div>
          <span className="stat-foot">
            {interviews.length > 0
              ? `${interviews.length} lịch phỏng vấn trong hệ thống`
              : 'Chưa có lịch phỏng vấn'}
          </span>
        </div>

        <div className="stat-card glass stagger-in" style={{ ['--i' as string]: 3 }}>
          <div className="stat-top">
            <span className="stat-label">Đã tuyển dụng</span>
            <span className="stat-icon" style={{ background: '#e7f8ef', color: '#0c9d5b' }}>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M20 6L9 17l-5-5" />
              </svg>
            </span>
          </div>
          <div className="stat-row">
            <span className="stat-value">{loading || !funnel ? '—' : <RollingNumber value={funnel.hired} />}</span>
            {hiredRate !== null && hiredRate !== undefined && funnel && funnel.submitted > 0 && (
              <span className="stat-delta up">{hiredRate.toFixed(1)}%</span>
            )}
          </div>
          <span className="stat-foot">Tỷ lệ trúng tuyển trên tổng hồ sơ</span>
        </div>
      </div>

      {/* Main grid */}
      <div className="dash-grid">
        {/* Left column */}
        <div className="dash-stack">
          <div className="panel">
            <div className="panel-h">
              <div>
                <div className="panel-title">Tiến độ tuyển dụng</div>
                <div className="panel-sub">Số hồ sơ theo từng mốc trong 30 ngày qua</div>
              </div>
              <Link to="/recruiter/statistics" className="panel-link">
                Xem thống kê →
              </Link>
            </div>

            {loading ? (
              <div className="bar-chart" role="status" aria-label="Đang tải số liệu" aria-busy="true">
                {[62, 48, 36, 24, 14].map((h, i) => (
                  <div className="bar-col" key={i}>
                    <span className="skeleton skeleton-line" style={{ width: 26 }} />
                    <div className="bar-track">
                      <div
                        className="skeleton skeleton-bar"
                        style={{ height: `${h}%`, ['--i' as string]: i }}
                      />
                    </div>
                    <span className="skeleton skeleton-line" style={{ width: 46 }} />
                  </div>
                ))}
              </div>
            ) : !funnel ? (
              <div style={{ padding: '24px 0', color: 'var(--muted)', fontSize: 13 }}>
                Chưa thể tải số liệu thống kê.
              </div>
            ) : (
              <>
                <div className="bar-chart" role="img" aria-label="Biểu đồ tiến độ tuyển dụng theo giai đoạn">
                  {progress.map((item, index) => {
                    const pct = item.count > 0 ? Math.max(8, Math.round((item.count / progressMax) * 100)) : 3;
                    return (
                      <div
                        className="bar-col stagger-in"
                        key={item.label}
                        style={{ ['--i' as string]: index }}
                      >
                        <span className="bar-value">{item.count}</span>
                        <div className="bar-track">
                          <div
                            className={`bar-fill ${item.cls}`}
                            style={{ height: `${pct}%` }}
                            title={`${item.label}: ${item.count} hồ sơ`}
                          />
                        </div>
                        <span className="bar-label">{item.label}</span>
                      </div>
                    );
                  })}
                </div>
                {funnel.submitted === 0 && (
                  <p style={{ marginTop: 12, fontSize: 12.5, color: 'var(--muted)' }}>
                    Không có hồ sơ trong khoảng đã chọn. Tỷ lệ chưa xác định.
                  </p>
                )}
              </>
            )}
          </div>

          <div className="ai-banner glass">
            <p>
              <span className="tag">✨ Gợi ý</span>
              Phân tích tỷ lệ chuyển đổi giữa các giai đoạn để biết điểm nghẽn trong quy trình tuyển dụng.
            </p>
            <Link to="/recruiter/statistics" className="btn primary sm">
              Phân tích ngay
            </Link>
          </div>

          <div className="panel">
            <div className="panel-h">
              <div>
                <div className="panel-title">Hồ sơ ứng viên mới</div>
                <div className="panel-sub">Những ứng viên vừa ứng tuyển gần đây</div>
              </div>
              <Link to="/recruiter/applications" className="panel-link">
                Xem tất cả →
              </Link>
            </div>

            {loading ? (
              <div className="skeleton-list" role="status" aria-label="Đang tải hồ sơ" aria-busy="true">
                {[0, 1, 2].map((i) => (
                  <div className="skeleton-row" key={i} style={{ ['--i' as string]: i }}>
                    <span className="skeleton skeleton-av" />
                    <div className="skeleton-row-main">
                      <span className="skeleton skeleton-line" style={{ width: '46%' }} />
                      <span className="skeleton skeleton-line" style={{ width: '68%' }} />
                    </div>
                    <span className="skeleton skeleton-pill" />
                  </div>
                ))}
              </div>
            ) : recentApplications.length === 0 ? (
              <p style={{ color: 'var(--muted)', fontSize: 13 }}>Chưa có hồ sơ ứng tuyển nào.</p>
            ) : (
              <div>
                {recentApplications.map((app, index) => {
                  const name = app.candidateSnapshot?.name || 'Ứng viên';
                  return (
                    <Link
                      key={app.applicationId}
                      to={`/recruiter/applications/${app.applicationId}`}
                      className="list-row stagger-in"
                      style={{ ['--i' as string]: index }}
                    >
                      <span className={`av ${AVATAR_TONES[index % AVATAR_TONES.length]}`} style={{ width: 36, height: 36 }}>
                        {initialsOf(name)}
                      </span>
                      <div className="list-main">
                        <div className="list-title">{name}</div>
                        <div className="list-sub">{app.jobTitle || 'Vị trí ứng tuyển'}</div>
                      </div>
                      <StatusBadge status={app.status} />
                      <span className="list-meta" style={{ color: 'var(--muted)', fontWeight: 500, minWidth: 78 }}>
                        {formatDateTime(app.submittedAt)}
                      </span>
                    </Link>
                  );
                })}
              </div>
            )}
          </div>
        </div>

        {/* Right column */}
        <div className="dash-stack">
          <div className="panel">
            <div className="panel-h">
              <div>
                <div className="panel-title">Lịch phỏng vấn sắp tới</div>
                <div className="panel-sub">Các buổi phỏng vấn gần nhất</div>
              </div>
              <Link to="/interviews" className="panel-link">
                Xem tất cả →
              </Link>
            </div>

            <div className="mini-week">
              {weekDays.map((day, index) => (
                <div
                  key={day.label}
                  className={`mini-week-day stagger-in ${day.isToday ? 'on' : ''}`.trim()}
                  style={{ ['--i' as string]: index }}
                >
                  <span>{day.label}</span>
                  <b>{day.date}</b>
                </div>
              ))}
            </div>

            {loading ? (
              <div className="skeleton-list" role="status" aria-label="Đang tải lịch" aria-busy="true">
                {[0, 1, 2].map((i) => (
                  <div className="skeleton-row" key={i} style={{ ['--i' as string]: i }}>
                    <span className="skeleton skeleton-dot" />
                    <div className="skeleton-row-main">
                      <span className="skeleton skeleton-line" style={{ width: '52%' }} />
                      <span className="skeleton skeleton-line" style={{ width: '36%' }} />
                    </div>
                    <span className="skeleton skeleton-line" style={{ width: 62 }} />
                  </div>
                ))}
              </div>
            ) : upcomingInterviews.length === 0 ? (
              <p style={{ color: 'var(--muted)', fontSize: 13 }}>Chưa có lịch phỏng vấn sắp tới.</p>
            ) : (
              <div>
                {upcomingInterviews.map((item, index) => (
                  <Link
                    key={item.id}
                    to={`/interviews/${item.id}`}
                    className="list-row stagger-in"
                    style={{ ['--i' as string]: index }}
                  >
                    <span
                      className="legend-dot"
                      style={{
                        width: 10,
                        height: 10,
                        background: item.status === 'CONFIRMED' ? 'var(--green)' : 'var(--amber)',
                      }}
                    />
                    <div className="list-main">
                      <div className="list-title">{item.candidateName}</div>
                      <div className="list-sub">{item.jobTitle}</div>
                    </div>
                    <span className="av-stack" aria-hidden="true">
                      <span className={`av ${AVATAR_TONES[index % AVATAR_TONES.length]}`} style={{ width: 24, height: 24 }}>
                        {initialsOf(item.candidateName || 'U')}
                      </span>
                    </span>
                    <span className="list-meta">{formatDateTime(item.startAt)}</span>
                  </Link>
                ))}
              </div>
            )}
          </div>

          <div className="panel">
            <div className="panel-h">
              <div>
                <div className="panel-title">Trạng thái hồ sơ</div>
                <div className="panel-sub">Phân bổ hồ sơ theo kết quả</div>
              </div>
            </div>

            {loading || !funnel ? (
              <div className="donut-wrap" role="status" aria-label="Đang tải số liệu" aria-busy="true">
                <div className="skeleton skeleton-donut" />
                <div className="skeleton-row-main skeleton-legend" style={{ flex: 1 }}>
                  {[70, 52, 44].map((w, i) => (
                    <span
                      key={i}
                      className="skeleton skeleton-line"
                      style={{ width: `${w}%`, ['--i' as string]: i }}
                    />
                  ))}
                </div>
              </div>
            ) : (
              <div className="donut-wrap">
                <div className="donut" role="img" aria-label={`Tổng ${statusTotal} hồ sơ`}>
                  <svg viewBox="0 0 128 128">
                    <circle cx="64" cy="64" r={DONUT_R} fill="none" stroke="var(--track)" strokeWidth="14" />
                    {statusTotal > 0 &&
                      donutSegments.map((seg) => {
                        if (seg.count <= 0) return null;
                        const fraction = seg.count / statusTotal;
                        const dash = fraction * DONUT_C;
                        const el = (
                          <circle
                            key={seg.label}
                            cx="64"
                            cy="64"
                            r={DONUT_R}
                            fill="none"
                            stroke={seg.color}
                            strokeWidth="14"
                            strokeDasharray={`${dash} ${DONUT_C - dash}`}
                            strokeDashoffset={-donutOffset}
                          />
                        );
                        donutOffset += dash;
                        return el;
                      })}
                  </svg>
                  <div className="donut-center">
                    <b><RollingNumber value={statusTotal} /></b>
                    <span>Tổng hồ sơ</span>
                  </div>
                </div>
                <div className="donut-legend">
                  {donutSegments.map((seg, index) => (
                    <div
                      className="legend-row stagger-in"
                      key={seg.label}
                      style={{ ['--i' as string]: index + 3 }}
                    >
                      <span className="legend-dot" style={{ background: seg.color }} />
                      <span>{seg.label}</span>
                      <b><RollingNumber value={seg.count} /></b>
                    </div>
                  ))}
                  <div className="legend-row">
                    <span className="legend-dot" style={{ background: 'var(--line2)' }} />
                    <span className="muted">Tỷ lệ trúng tuyển</span>
                    <b>{hiredRate === null || hiredRate === undefined ? '—' : `${hiredRate.toFixed(1)}%`}</b>
                  </div>
                </div>
              </div>
            )}
          </div>

          {conversion.length > 0 && (
            <div className="panel">
              <div className="panel-h">
                <div>
                  <div className="panel-title">Tỷ lệ chuyển đổi</div>
                  <div className="panel-sub">Hiệu quả từng giai đoạn tuyển dụng</div>
                </div>
              </div>
              <div>
                {conversion.map((item, index) => (
                  <div
                    className="rate-row stagger-in"
                    key={item.label}
                    style={{ ['--i' as string]: index }}
                  >
                    <span>{item.label}</span>
                    <div className="rate-track">
                      <div
                        className="rate-fill"
                        style={{ width: `${Math.max(0, Math.min(100, item.value as number))}%` }}
                      />
                    </div>
                    <b>{(item.value as number).toFixed(0)}%</b>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </div>
    </section>
  );
};
