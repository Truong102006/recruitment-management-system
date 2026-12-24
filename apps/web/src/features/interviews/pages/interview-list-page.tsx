import React, { useState, useEffect, useCallback, useMemo, useRef } from 'react';
import { useNavigate } from 'react-router-dom';
import { interviewsApi, type InterviewItem } from '../api/interviews.api';
import { useCompanyContext } from '../../companies/context/company-context';
import {
  InterviewCalendar,
  type InterviewEvent,
} from '../../../components/calendar/interview-calendar';
import { Dialog } from '../../../components/ui/dialog';
import { ApiException } from '../../../lib/http/api-client';
import type { CandidateApplicationDto, CompanyMemberDto } from '@rms/contracts/public';

export const InterviewListPage: React.FC = () => {
  const navigate = useNavigate();
  const { currentCompanyId, currentRole } = useCompanyContext();

  const schedulingCompany =
    currentRole === 'OWNER' || currentRole === 'RECRUITER' ? currentCompanyId : null;
  const [interviews, setInterviews] = useState<InterviewItem[]>([]);
  const [applications, setApplications] = useState<
    Array<CandidateApplicationDto & { jobTitle?: string }>
  >([]);
  const [members, setMembers] = useState<CompanyMemberDto[]>([]);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);

  // UI21: Schedule Interview Modal state (UC08, BR10, BR11)
  const [showScheduleModal, setShowScheduleModal] = useState<boolean>(false);
  const [scheduling, setScheduling] = useState<boolean>(false);
  const [scheduleError, setScheduleError] = useState<string | null>(null);

  // Schedule Form State
  const [selectedAppId, setSelectedAppId] = useState<string>('');
  const [startAt, setStartAt] = useState<string>('');
  const [durationMinutes, setDurationMinutes] = useState<number>(60);
  const [selectedInterviewerIds, setSelectedInterviewerIds] = useState<string[]>([]);

  const requestVersion = useRef(0);
  const loadData = useCallback(async () => {
    const request = ++requestVersion.current;
    setLoading(true);
    setError(null);
    try {
      const [ivList, options] = await Promise.all([
        interviewsApi.getInterviews(
          schedulingCompany ? { companyId: schedulingCompany } : undefined,
        ),
        schedulingCompany ? interviewsApi.getSchedulingOptions(schedulingCompany) : null,
      ]);
      if (request !== requestVersion.current) return;
      setInterviews(ivList);
      const eligible = options?.applications ?? [];
      const availableMembers = options?.members ?? [];
      setApplications(eligible);
      setMembers(availableMembers);
      setSelectedInterviewerIds((ids) =>
        ids.filter((id) => availableMembers.some((m) => m.userId === id)),
      );
      setSelectedAppId((current) =>
        eligible.some((app) => app.applicationId === current)
          ? current
          : (eligible[0]?.applicationId ?? ''),
      );
    } catch (err: unknown) {
      if (request !== requestVersion.current) return;
      setApplications([]);
      setMembers([]);
      setError(
        err instanceof ApiException
          ? err.message || 'Không thể tải lịch phỏng vấn'
          : 'Đã có lỗi xảy ra',
      );
    } finally {
      if (request === requestVersion.current) setLoading(false);
    }
  }, [schedulingCompany]);

  useEffect(() => {
    void loadData();
    return () => {
      requestVersion.current++;
    };
  }, [loadData]);

  // The shared calendar groups closed proposals with cancelled interviews.
  const calendarEvents = useMemo<InterviewEvent[]>(() => {
    return interviews.map((iv) => ({
      id: iv.id,
      title: [
        iv.candidateName,
        iv.jobTitle,
        ['DECLINED', 'EXPIRED'].includes(iv.status) ? iv.status : '',
      ]
        .filter(Boolean)
        .join(' — '),
      startAt: iv.startAt,
      endAt: iv.endAt,
      status: iv.status === 'DECLINED' || iv.status === 'EXPIRED' ? 'CANCELLED' : iv.status,
      candidateName: iv.candidateName,
      jobTitle: iv.jobTitle,
      mode: iv.format,
      interviewerNames: iv.interviewers.map((i) => i.fullName),
    }));
  }, [interviews]);

  // Handle Schedule Submit (UI21, BR10)
  const handleScheduleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const appId = selectedAppId || (applications.length > 0 ? applications[0]!.applicationId : '');
    if (!appId) {
      setScheduleError('Vui lòng chọn hồ sơ ứng viên để xếp lịch.');
      return;
    }

    if (!startAt) {
      setScheduleError('Vui lòng chọn thời gian bắt đầu phỏng vấn.');
      return;
    }

    // BR10: start_at phải ở tương lai
    const startDate = new Date(startAt + ':00+07:00');
    if (isNaN(startDate.getTime()) || startDate.getTime() <= Date.now()) {
      setScheduleError(
        'Thời gian bắt đầu phỏng vấn phải ở tương lai so với thời điểm hiện tại (BR10).',
      );
      return;
    }

    // BR10: duration 15 to 120 minutes
    if (!Number.isInteger(durationMinutes) || durationMinutes < 15 || durationMinutes > 120) {
      setScheduleError('Thời lượng phỏng vấn phải từ 15 đến 120 phút (BR10).');
      return;
    }

    // BR10: at least one interviewer
    if (selectedInterviewerIds.length === 0) {
      setScheduleError('Vui lòng phân công ít nhất một người phỏng vấn (BR10).');
      return;
    }

    setScheduling(true);
    setScheduleError(null);

    try {
      await interviewsApi.scheduleInterview({
        applicationId: appId,
        startAt: `${startAt}:00+07:00`,
        durationMinutes,
        interviewerIds: selectedInterviewerIds,
      });

      setShowScheduleModal(false);
      setSuccessMessage('Xếp lịch phỏng vấn mới thành công!');
      await loadData();
    } catch (err: unknown) {
      if (err instanceof ApiException) {
        setScheduleError(err.message || 'Không thể xếp lịch phỏng vấn');
      } else {
        setScheduleError('Đã có lỗi xảy ra');
      }
    } finally {
      setScheduling(false);
    }
  };

  const toggleInterviewer = (userId: string) => {
    setSelectedInterviewerIds((prev) =>
      prev.includes(userId) ? prev.filter((id) => id !== userId) : [...prev, userId],
    );
  };

  if (loading) {
    return (
      <div
        className="interview-list-page"
        data-testid="ui13-interviews"
        style={{ padding: '2rem' }}
      >
        <div className="panel" style={{ textAlign: 'center', color: 'var(--muted)' }}>
          Đang tải lịch phỏng vấn...
        </div>
      </div>
    );
  }

  return (
    <div
      className="interview-list-page"
      data-testid="ui13-interviews"
      style={{ maxWidth: '1280px', margin: '0 auto', padding: '0 0 1.5rem' }}
    >
      <div className="page-head">
        <div>
          <h1 className="page-title">Lịch phỏng vấn (UI13)</h1>
          <p className="page-sub">
            Xem toàn bộ lịch theo định dạng Lịch tháng (Month Calendar) hoặc Dòng thời gian
            (Agenda).
          </p>
        </div>

        {schedulingCompany && (
          <button
            type="button"
            data-testid="open-schedule-modal-btn"
            className="btn primary"
            onClick={() => setShowScheduleModal(true)}
          >
            + Xếp lịch phỏng vấn (UI21)
          </button>
        )}
      </div>

      {/* Notifications */}
      {successMessage && (
        <div
          data-testid="success-alert"
          role="status"
          className="success-banner fly-toast"
          style={{
            padding: '0.85rem 1.25rem',
            background: 'var(--color-success-subtle)',
            border: '1px solid rgba(18,183,106,.35)',
            borderRadius: '14px',
            marginBottom: '1.25rem',
            color: 'var(--color-success)',
            fontWeight: 500,
          }}
        >
          <span className="alert-icon" aria-hidden="true">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.6" strokeLinecap="round" strokeLinejoin="round">
              <path d="M20 6L9 17l-5-5" />
            </svg>
          </span>
          <span className="alert-body">{successMessage}</span>
        </div>
      )}

      {error && (
        <div
          data-testid="error-alert"
          style={{
            padding: '0.85rem 1.25rem',
            background: 'var(--color-danger-subtle)',
            border: '1px solid rgba(240,68,56,.35)',
            borderRadius: '14px',
            marginBottom: '1.25rem',
            color: 'var(--color-danger)',
            fontWeight: 500,
          }}
        >
          {error}
        </div>
      )}

      {/* Interview Calendar Component */}
      <InterviewCalendar
        events={calendarEvents}
        onSelectEvent={(event) => navigate('/interviews/' + event.id)}
      />

      {/* UI21: Schedule Interview Dialog (UC08, BR10, BR11) */}
      <Dialog
        open={showScheduleModal}
        onClose={() => setShowScheduleModal(false)}
        title="Xếp lịch phỏng vấn mới (UI21)"
        description="Quy tắc nghiệp vụ BR10: Thời gian bắt đầu phải ở tương lai, thời lượng 15-120 phút, chỉ định ít nhất 1 interviewer."
      >
        <form onSubmit={handleScheduleSubmit} data-testid="schedule-interview-form">
          {scheduleError && (
            <div
              data-testid="schedule-error-alert"
              style={{
                padding: '0.7rem 1rem',
                background: 'var(--color-danger-subtle)',
                color: 'var(--color-danger)',
                borderRadius: '12px',
                marginBottom: '1rem',
                fontSize: '0.88rem',
                fontWeight: 500,
              }}
            >
              {scheduleError}
            </div>
          )}

          {/* Select Application */}
          <div style={{ marginBottom: '1rem' }}>
            <label
              htmlFor="select-candidate"
              style={{ display: 'block', fontWeight: 600, fontSize: '13.5px', color: 'var(--ink2)', marginBottom: '0.45rem' }}
            >
              Ứng viên & Vị trí ứng tuyển <span style={{ color: 'var(--color-danger)' }}>*</span>
            </label>
            <select
              id="select-candidate"
              data-testid="select-application-input"
              value={selectedAppId}
              onChange={(e) => setSelectedAppId(e.target.value)}
              style={{
                width: '100%',
                padding: '0.65rem 0.85rem',
                borderRadius: '12px',
                border: '1px solid var(--line2)',
                background: 'var(--soft2)',
                color: 'var(--ink)',
                fontSize: '0.9rem',
                outline: 'none',
              }}
            >
              {applications.map((app) => (
                <option key={app.applicationId} value={app.applicationId}>
                  {app.candidateSnapshot.name} — {app.jobTitle || app.jobId} ({app.status})
                </option>
              ))}
            </select>
          </div>

          {/* Date & Time */}
          <div
            style={{
              display: 'grid',
              gridTemplateColumns: '1fr 150px',
              gap: '1rem',
              marginBottom: '1rem',
            }}
          >
            <div>
              <label
                htmlFor="schedule-start-at"
                style={{ display: 'block', fontWeight: 600, fontSize: '13.5px', color: 'var(--ink2)', marginBottom: '0.45rem' }}
              >
                Thời gian bắt đầu (giờ Việt Nam){' '}
                <span style={{ color: 'var(--color-danger)' }}>*</span>
              </label>
              <input
                id="schedule-start-at"
                data-testid="schedule-start-at-input"
                type="datetime-local"
                value={startAt}
                onChange={(e) => setStartAt(e.target.value)}
                style={{
                  width: '100%',
                  padding: '0.65rem 0.85rem',
                  borderRadius: '12px',
                  border: '1px solid var(--line2)',
                  background: 'var(--soft2)',
                  color: 'var(--ink)',
                  fontSize: '0.9rem',
                  outline: 'none',
                }}
              />
            </div>

            <div>
              <label
                htmlFor="schedule-duration"
                style={{ display: 'block', fontWeight: 600, fontSize: '13.5px', color: 'var(--ink2)', marginBottom: '0.45rem' }}
              >
                Thời lượng (phút)
              </label>
              <input
                type="number"
                min={15}
                max={120}
                required
                id="schedule-duration"
                data-testid="schedule-duration-select"
                value={durationMinutes}
                onChange={(e) => setDurationMinutes(parseInt(e.target.value, 10))}
                style={{
                  width: '100%',
                  padding: '0.65rem 0.85rem',
                  borderRadius: '12px',
                  border: '1px solid var(--line2)',
                  background: 'var(--soft2)',
                  color: 'var(--ink)',
                  fontSize: '0.9rem',
                  outline: 'none',
                }}
              />
            </div>
          </div>

          {/* Interviewers Multi-select (BR10) */}
          <div style={{ marginBottom: '1.25rem' }}>
            <label style={{ display: 'block', fontWeight: 600, fontSize: '13.5px', color: 'var(--ink2)', marginBottom: '0.45rem' }}>
              Người phỏng vấn (Ít nhất 1 interviewer){' '}
              <span style={{ color: 'var(--color-danger)' }}>*</span>
            </label>
            <div
              data-testid="interviewers-selector"
              style={{
                display: 'flex',
                flexWrap: 'wrap',
                gap: '0.5rem',
                maxHeight: '132px',
                overflowY: 'auto',
                padding: '0.75rem',
                background: 'var(--soft2)',
                borderRadius: '14px',
                border: '1px solid var(--line)',
              }}
            >
              {members.map((m) => {
                const isSelected = selectedInterviewerIds.includes(m.userId);
                return (
                  <button
                    key={m.userId}
                    type="button"
                    data-testid={`interviewer-chip-${m.userId}`}
                    aria-pressed={isSelected}
                    disabled={!isSelected && selectedInterviewerIds.length >= 10}
                    onClick={() => toggleInterviewer(m.userId)}
                    style={{
                      padding: '0.4rem 0.8rem',
                      borderRadius: '9999px',
                      border: `1px solid ${isSelected ? 'var(--blue)' : 'var(--line2)'}`,
                      background: isSelected ? 'var(--blue)' : '#fff',
                      color: isSelected ? '#fff' : 'var(--ink2)',
                      fontSize: '0.8rem',
                      cursor: 'pointer',
                      fontWeight: isSelected ? 600 : 500,
                      boxShadow: isSelected ? '0 6px 14px rgba(47,107,255,.25)' : 'none',
                      transition: 'all .15s',
                    }}
                  >
                    {m.fullName || m.email} ({m.role}) {isSelected && '✓'}
                  </button>
                );
              })}
            </div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
            <button
              type="button"
              className="btn sm"
              onClick={() => setShowScheduleModal(false)}
            >
              Hủy
            </button>
            <button
              type="submit"
              className={`btn primary sm ${scheduling ? 'is-loading' : ''}`.trim()}
              data-testid="confirm-schedule-btn"
              disabled={scheduling}
              aria-busy={scheduling ? 'true' : undefined}
              style={{ opacity: scheduling ? 0.9 : 1 }}
            >
              <span className="btn-label">
                {scheduling ? 'Đang xếp lịch...' : 'Xác nhận xếp lịch'}
              </span>
              {scheduling && <span className="btn-spinner" aria-hidden="true" />}
            </button>
          </div>
        </form>
      </Dialog>
    </div>
  );
};
