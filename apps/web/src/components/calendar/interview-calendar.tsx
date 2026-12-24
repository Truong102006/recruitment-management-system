import React, { useState, useMemo } from 'react';
import { StatusBadge } from '../ui/status-badge';

export interface InterviewEvent {
  id: string;
  title: string;
  startAt: string; // ISO
  endAt: string; // ISO
  status: 'PROPOSED' | 'CONFIRMED' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW';
  candidateName: string;
  jobTitle: string;
  mode: 'ONLINE' | 'IN_PERSON';
  interviewerNames?: string[];
}

export interface InterviewCalendarProps {
  events: InterviewEvent[];
  onSelectEvent?: (event: InterviewEvent) => void;
  defaultView?: 'calendar' | 'agenda';
  readOnly?: boolean;
}

const WEEKDAYS = ['T2', 'T3', 'T4', 'T5', 'T6', 'T7', 'CN'];
const MINI_WEEKDAYS = ['M', 'T', 'W', 'T', 'F', 'S', 'S'];
const AVATAR_TONES = ['p0', 'p1', 'p2', 'p3', 'p4'];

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

export const InterviewCalendar: React.FC<InterviewCalendarProps> = ({
  events,
  onSelectEvent,
  defaultView = 'agenda',
}) => {
  const [viewMode, setViewMode] = useState<'calendar' | 'agenda'>(defaultView);
  const [currentDate, setCurrentDate] = useState(() => new Date());
  const [selectedDate, setSelectedDate] = useState(() => new Date());

  const formatTime = (iso: string) => {
    const d = new Date(iso);
    return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`;
  };

  const formatDateLabel = (isoDateStr: string) => {
    const d = new Date(isoDateStr);
    const today = new Date();
    const isToday =
      d.getDate() === today.getDate() &&
      d.getMonth() === today.getMonth() &&
      d.getFullYear() === today.getFullYear();

    const tomorrow = new Date(today);
    tomorrow.setDate(tomorrow.getDate() + 1);
    const isTomorrow =
      d.getDate() === tomorrow.getDate() &&
      d.getMonth() === tomorrow.getMonth() &&
      d.getFullYear() === tomorrow.getFullYear();

    if (isToday) return 'Hôm nay';
    if (isTomorrow) return 'Ngày mai';

    const dayOfWeek = d.getDay() === 0 ? 'Chủ nhật' : `Thứ ${d.getDay() + 1}`;
    return `${dayOfWeek}, ${String(d.getDate()).padStart(2, '0')}/${String(d.getMonth() + 1).padStart(2, '0')}/${d.getFullYear()}`;
  };

  // Group events by date for Agenda view
  const groupedEvents = useMemo(() => {
    const sorted = [...events].sort(
      (a, b) => new Date(a.startAt).getTime() - new Date(b.startAt).getTime(),
    );
    const groups: Record<string, InterviewEvent[]> = {};

    for (const evt of sorted) {
      const dateKey = evt.startAt.slice(0, 10);
      if (!groups[dateKey]) {
        groups[dateKey] = [];
      }
      groups[dateKey].push(evt);
    }

    return Object.entries(groups).map(([date, items]) => ({ date, items }));
  }, [events]);

  // Calendar Month calculations
  const year = currentDate.getFullYear();
  const month = currentDate.getMonth();
  const today = new Date();

  const daysInMonth = useMemo(() => {
    const firstDay = new Date(year, month, 1).getDay(); // 0 is Sunday
    // adjust so Monday is 0: Sunday becomes 6
    const startingBlankDays = firstDay === 0 ? 6 : firstDay - 1;
    const totalDays = new Date(year, month + 1, 0).getDate();

    const days: (number | null)[] = [];
    for (let i = 0; i < startingBlankDays; i++) {
      days.push(null);
    }
    for (let i = 1; i <= totalDays; i++) {
      days.push(i);
    }
    return days;
  }, [year, month]);

  const handlePrevMonth = () => {
    setCurrentDate(new Date(year, month - 1, 1));
  };

  const handleNextMonth = () => {
    setCurrentDate(new Date(year, month + 1, 1));
  };

  const dateKeyOf = (y: number, m: number, d: number) =>
    `${y}-${String(m + 1).padStart(2, '0')}-${String(d).padStart(2, '0')}`;

  const eventDateKeys = useMemo(() => new Set(events.map((e) => e.startAt.slice(0, 10))), [events]);

  // The next upcoming event (or the first one) is highlighted as the vivid blue card
  const featuredEventId = useMemo(() => {
    const now = Date.now();
    const upcoming = [...events]
      .filter((e) => e.status !== 'CANCELLED')
      .sort((a, b) => Date.parse(a.startAt) - Date.parse(b.startAt))
      .find((e) => Date.parse(e.startAt) >= now);
    return upcoming?.id ?? null;
  }, [events]);

  const typeCounts = useMemo(
    () => ({
      online: events.filter((e) => e.mode === 'ONLINE').length,
      inPerson: events.filter((e) => e.mode === 'IN_PERSON').length,
      confirmed: events.filter((e) => e.status === 'CONFIRMED').length,
      proposed: events.filter((e) => e.status === 'PROPOSED').length,
    }),
    [events],
  );

  const renderAvatars = (evt: InterviewEvent) => {
    const names = [evt.candidateName, ...(evt.interviewerNames ?? [])].filter(Boolean).slice(0, 3);
    if (names.length === 0) return null;
    return (
      <span className="av-stack" aria-hidden="true">
        {names.map((name, index) => (
          <span
            key={`${name}-${index}`}
            className={`av ${AVATAR_TONES[index % AVATAR_TONES.length]}`}
            style={{ width: 22, height: 22, fontSize: 9 }}
          >
            {initialsOf(name)}
          </span>
        ))}
      </span>
    );
  };

  const viewSwitch = (
    <div className="seg" role="tablist" aria-label="Chế độ xem lịch phỏng vấn">
      <button
        type="button"
        role="tab"
        aria-selected={viewMode === 'agenda'}
        onClick={() => setViewMode('agenda')}
        className={`btn sm ${viewMode === 'agenda' ? 'primary' : ''}`}
        data-testid="tab-agenda"
      >
        Chương trình (Agenda)
      </button>
      <button
        type="button"
        role="tab"
        aria-selected={viewMode === 'calendar'}
        onClick={() => setViewMode('calendar')}
        className={`btn sm ${viewMode === 'calendar' ? 'primary' : ''}`}
        data-testid="tab-calendar"
      >
        Lịch tháng (Calendar)
      </button>
    </div>
  );

  return (
    <div className="interview-calendar-card" style={{ width: '100%' }}>
      {/* View Switcher and Controls */}
      <div
        style={{
          display: 'flex',
          justifyContent: 'flex-end',
          alignItems: 'center',
          flexWrap: 'wrap',
          gap: '12px',
          marginBottom: '16px',
        }}
      >
        {viewSwitch}
      </div>

      {/* AGENDA VIEW */}
      {viewMode === 'agenda' && (
        <div
          className="agenda-view"
          data-testid="agenda-view"
          style={{ display: 'flex', flexDirection: 'column', gap: '20px' }}
        >
          {groupedEvents.length === 0 ? (
            <div className="panel" style={{ textAlign: 'center', padding: '40px', color: 'var(--muted)' }}>
              Chưa có lịch phỏng vấn nào.
            </div>
          ) : (
            groupedEvents.map(({ date, items }, groupIndex) => (
              <div key={date}>
                <h4 className="agenda-group-label">{formatDateLabel(items[0]?.startAt ?? date)}</h4>

                <div style={{ display: 'flex', flexDirection: 'column', gap: '10px' }}>
                  {items.map((evt, itemIndex) => (
                    <article
                      key={evt.id}
                      className="agenda-card stagger-in"
                      style={{ ['--i' as string]: groupIndex + itemIndex }}
                      onClick={() => onSelectEvent?.(evt)}
                    >
                      {/* Time */}
                      <div className="agenda-time">
                        <b>{formatTime(evt.startAt)}</b>
                        <span>{formatTime(evt.endAt)}</span>
                      </div>

                      {/* Info */}
                      <div style={{ minWidth: 0 }}>
                        <div className="agenda-title">{evt.candidateName}</div>
                        <div className="agenda-sub">
                          {evt.jobTitle}
                          {evt.interviewerNames && evt.interviewerNames.length > 0 && (
                            <span> · Phỏng vấn bởi: {evt.interviewerNames.join(', ')}</span>
                          )}
                        </div>
                      </div>

                      {/* Badges */}
                      <div className="agenda-badges">
                        {renderAvatars(evt)}
                        <StatusBadge status={evt.mode} />
                        <StatusBadge status={evt.status} />
                      </div>
                    </article>
                  ))}
                </div>
              </div>
            ))
          )}
        </div>
      )}

      {/* CALENDAR VIEW */}
      {viewMode === 'calendar' && (
        <div className="cal-layout" data-testid="calendar-view">
          {/* Left rail: mini calendar + event types */}
          <div className="cal-side">
            <div className="cal-mini">
              <div className="cal-mini-head">
                <span className="cal-mini-title">
                  <span className="ico" aria-hidden="true">
                    <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <rect x="3" y="5" width="18" height="16" rx="3" />
                      <path d="M3 10h18M8 3v4M16 3v4" />
                    </svg>
                  </span>
                  Tháng {month + 1} / {year}
                </span>
                <div className="cal-nav">
                  <button type="button" onClick={handlePrevMonth} aria-label="Tháng trước">
                    ◀
                  </button>
                  <button type="button" onClick={handleNextMonth} aria-label="Tháng sau">
                    ▶
                  </button>
                </div>
              </div>

              <div className="cal-mini-weekdays" aria-hidden="true">
                {MINI_WEEKDAYS.map((wd, i) => (
                  <span key={`${wd}-${i}`}>{wd}</span>
                ))}
              </div>

              <div className="cal-mini-grid">
                {daysInMonth.map((dayNum, idx) => {
                  if (dayNum === null) {
                    return <span key={`mini-blank-${idx}`} />;
                  }
                  const isToday =
                    dayNum === today.getDate() &&
                    month === today.getMonth() &&
                    year === today.getFullYear();
                  const isSelected =
                    dayNum === selectedDate.getDate() &&
                    month === selectedDate.getMonth() &&
                    year === selectedDate.getFullYear();
                  const hasEvt = eventDateKeys.has(dateKeyOf(year, month, dayNum));
                  return (
                    <button
                      key={`mini-day-${dayNum}`}
                      type="button"
                      className={`cal-mini-day ${isToday ? 'today' : ''} ${isSelected ? 'sel' : ''} ${hasEvt ? 'has-evt' : ''}`}
                      onClick={() => setSelectedDate(new Date(year, month, dayNum))}
                      aria-label={`Ngày ${dayNum}/${month + 1}/${year}`}
                      aria-pressed={isSelected}
                    >
                      {dayNum}
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="cal-types">
              <div className="cal-mini-title" style={{ marginBottom: '6px' }}>
                Loại lịch
              </div>
              <div className="cal-type-row">
                <span className="dot" style={{ background: 'var(--blue)' }} />
                Trực tuyến (Online)
                <span className="cnt">{typeCounts.online}</span>
              </div>
              <div className="cal-type-row">
                <span className="dot" style={{ background: 'var(--green)' }} />
                Trực tiếp (In-person)
                <span className="cnt">{typeCounts.inPerson}</span>
              </div>
              <div className="cal-type-row">
                <span className="dot" style={{ background: 'var(--amber)' }} />
                Đề xuất
                <span className="cnt">{typeCounts.proposed}</span>
              </div>
              <div className="cal-type-row">
                <span className="dot" style={{ background: '#7c5cff' }} />
                Đã xác nhận
                <span className="cnt">{typeCounts.confirmed}</span>
              </div>
            </div>
          </div>

          {/* Main month board */}
          <div className="cal-main">
            <div className="cal-main-head">
              <span className="cal-month-label">
                Tháng {month + 1}, {year}
                <span className="pill" style={{ ['--c' as string]: 'var(--blue)' }}>
                  {events.length} buổi phỏng vấn
                </span>
              </span>
            </div>

            <div className="cal-grid">
              {WEEKDAYS.map((wd, idx) => {
                const dayOfWeekToday = (today.getDay() + 6) % 7; // Monday = 0
                const isTodayCol =
                  month === today.getMonth() &&
                  year === today.getFullYear() &&
                  idx === dayOfWeekToday;
                return (
                  <div key={wd} className={`cal-weekday ${isTodayCol ? 'today' : ''}`}>
                    {wd}
                  </div>
                );
              })}

              {daysInMonth.map((dayNum, idx) => {
                if (dayNum === null) {
                  return <div key={`blank-${idx}`} className="cal-cell blank" aria-hidden="true" />;
                }

                const dateStr = dateKeyOf(year, month, dayNum);
                const dayEvents = events.filter((e) => e.startAt.startsWith(dateStr));
                const isToday =
                  dayNum === today.getDate() &&
                  month === today.getMonth() &&
                  year === today.getFullYear();
                const isSelected =
                  dayNum === selectedDate.getDate() &&
                  month === selectedDate.getMonth() &&
                  year === selectedDate.getFullYear();

                return (
                  <div
                    key={`day-${dayNum}`}
                    className={`cal-cell ${isToday ? 'today' : ''} ${isSelected ? 'sel' : ''}`}
                  >
                    <span className={`cal-daynum ${isToday ? 'today' : ''}`}>{dayNum}</span>

                    {dayEvents.slice(0, 2).map((e) => (
                      <div
                        key={e.id}
                        className={`cal-event ${e.id === featuredEventId ? 'featured' : ''}`}
                        onClick={() => onSelectEvent?.(e)}
                        role={onSelectEvent ? 'button' : undefined}
                        tabIndex={onSelectEvent ? 0 : undefined}
                        onKeyDown={(ke) => {
                          if (onSelectEvent && (ke.key === 'Enter' || ke.key === ' ')) {
                            ke.preventDefault();
                            onSelectEvent(e);
                          }
                        }}
                      >
                        <span className="t">
                          {formatTime(e.startAt)} – {formatTime(e.endAt)}
                        </span>
                        <span className="n">{e.candidateName}</span>
                        <span className="j">{e.jobTitle}</span>
                        {e.id === featuredEventId && (
                          <span className="who">
                            {renderAvatars(e)}
                            <span>{e.mode === 'ONLINE' ? 'Online' : 'Trực tiếp'}</span>
                          </span>
                        )}
                      </div>
                    ))}
                    {dayEvents.length > 2 && (
                      <span className="cal-more">+{dayEvents.length - 2} buổi khác</span>
                    )}
                  </div>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
