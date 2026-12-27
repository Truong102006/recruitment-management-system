import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import React from 'react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { InterviewDetailPage } from './interview-detail-page';
import { interviewsApi } from '../api/interviews.api';
import { apiClient } from '../../../lib/http/api-client';
import type { DevInterviewItem } from '../../../lib/mocks/dev-mock-store';

vi.mock('../api/interviews.api');

const mockInterviewWithPendingParticipant: DevInterviewItem = {
  id: 'iv-001',
  applicationId: 'app-001',
  candidateName: 'Đặng Minh Quân',
  candidateEmail: 'minhquan.dang@gmail.com',
  jobTitle: 'Senior Frontend Engineer',
  startAt: new Date(Date.now() + 5 * 60 * 1000).toISOString(), // 5 phút nữa bắt đầu (nằm trong cửa sổ)
  endAt: new Date(Date.now() + 65 * 60 * 1000).toISOString(),
  durationMinutes: 60,
  format: 'ONLINE',
  status: 'CONFIRMED',
  locationOrMeetingLink: 'https://meet.talento.vn/room-iv-001',
  interviewers: [{ userId: 'u-1', fullName: 'Võ Minh Trí', email: 'tri.vo@company.com' }],
  participants: [
    {
      userId: 'u-1',
      fullName: 'Võ Minh Trí',
      email: 'tri.vo@company.com',
      role: 'INTERVIEWER',
      responseStatus: 'ACCEPTED',
      attendanceStatus: null,
    },
    {
      userId: 'u-cand',
      fullName: 'Đặng Minh Quân',
      email: 'minhquan.dang@gmail.com',
      role: 'CANDIDATE',
      responseStatus: 'PENDING', // FE23: 1 người pending => hiển thị chờ xác nhận
      attendanceStatus: null,
    },
  ],
};

const mockInterviewAllAccepted: DevInterviewItem = {
  ...mockInterviewWithPendingParticipant,
  id: 'iv-002',
  participants: [
    {
      userId: 'u-1',
      fullName: 'Võ Minh Trí',
      email: 'tri.vo@company.com',
      role: 'INTERVIEWER',
      responseStatus: 'ACCEPTED',
      attendanceStatus: 'ATTENDED',
    },
    {
      userId: 'u-cand',
      fullName: 'Đặng Minh Quân',
      email: 'minhquan.dang@gmail.com',
      role: 'CANDIDATE',
      responseStatus: 'ACCEPTED',
      attendanceStatus: 'ATTENDED',
    },
  ],
};

const mockInterviewOutsideWindow: DevInterviewItem = {
  ...mockInterviewWithPendingParticipant,
  id: 'iv-003',
  // Bắt đầu 2 ngày sau => ngoài cửa sổ vào phòng
  startAt: new Date(Date.now() + 2 * 24 * 60 * 60 * 1000).toISOString(),
  endAt: new Date(Date.now() + 2 * 24 * 60 * 60 * 1000 + 60 * 60 * 1000).toISOString(),
};

describe('InterviewDetailPage (UI14, FE23, FE24)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  it('renders interview details and participant list correctly', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(
      mockInterviewWithPendingParticipant,
    );

    render(
      <MemoryRouter initialEntries={['/interviews/iv-001']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    expect(await screen.findByTestId('ui14-interview-detail')).toBeInTheDocument();
    expect(screen.getAllByText('Đặng Minh Quân', { exact: false }).length).toBeGreaterThan(0);
    expect(screen.getByText('Senior Frontend Engineer')).toBeInTheDocument();
    expect(screen.getByText('Võ Minh Trí')).toBeInTheDocument();
  });

  it('FE23: displays pending confirmation banner when any participant has PENDING responseStatus', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue({
      ...mockInterviewWithPendingParticipant,
      status: 'PROPOSED',
    });

    render(
      <MemoryRouter initialEntries={['/interviews/iv-001']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    expect(await screen.findByTestId('schedule-pending-alert')).toBeInTheDocument();
    expect(screen.getByText(/Cuộc họp vẫn đang ở trạng thái/i)).toBeInTheDocument();
  });

  it('FE23: does NOT display pending banner when all participants accepted', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(mockInterviewAllAccepted);

    render(
      <MemoryRouter initialEntries={['/interviews/iv-002']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    await screen.findByTestId('ui14-interview-detail');
    expect(screen.queryByTestId('schedule-pending-alert')).not.toBeInTheDocument();
  });

  it('FE24: enables enter room button when current time is within [startAt - 10m, endAt + 30m]', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(
      mockInterviewWithPendingParticipant,
    );

    render(
      <MemoryRouter initialEntries={['/interviews/iv-001']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    const joinBtn = await screen.findByTestId('join-room-btn');
    expect(joinBtn).not.toBeDisabled();
    expect(screen.getByText(/Vào phòng phỏng vấn/i)).toBeInTheDocument();
  });

  it('FE24: disables enter room button when current time is outside window', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(mockInterviewOutsideWindow);

    render(
      <MemoryRouter initialEntries={['/interviews/iv-003']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    const joinBtn = await screen.findByTestId('join-room-btn');
    expect(joinBtn).toBeDisabled();
    expect(screen.getByText(/Phòng họp mở trước giờ bắt đầu 10 phút/i)).toBeInTheDocument();
  });

  it('mounts UI22 attendance for managers and saves attendance via PATCH', async () => {
    const managedInterview = {
      ...mockInterviewWithPendingParticipant,
      canManage: true,
    } as DevInterviewItem;
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(managedInterview);
    const contextResponse = {
      id: 'iv-001',
      version: 2,
      status: 'CONFIRMED',
      endAt: '2026-12-16T08:00:00Z',
      serverTime: '2026-12-16T09:00:00Z',
      participants: [
        {
          userId: 'u-1',
          participantRole: 'INTERVIEWER',
          attendance: 'UNKNOWN',
          attendanceReason: null,
          version: 1,
          hasScorecard: false,
        },
      ],
    };
    const getSpy = vi.spyOn(apiClient, 'get').mockResolvedValue(contextResponse);
    const patchSpy = vi.spyOn(apiClient, 'patch').mockResolvedValue({});

    render(
      <MemoryRouter initialEntries={['/interviews/iv-001']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    await screen.findByTestId('interview-attendance-card');
    expect(await screen.findByText('Võ Minh Trí (INTERVIEWER)')).toBeInTheDocument();
    expect(getSpy).toHaveBeenCalledWith(
      '/interviews/iv-001/evaluation-context',
      expect.objectContaining({ signal: expect.any(AbortSignal) }),
    );

    fireEvent.change(screen.getByLabelText('Điểm danh'), { target: { value: 'ATTENDED' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu điểm danh' }));

    await waitFor(() => {
      expect(patchSpy).toHaveBeenCalledWith('/interviews/iv-001/attendance', {
        participantId: 'u-1',
        version: 1,
        attendance: 'ATTENDED',
        reason: '',
      });
    });
  });

  it('hides UI22 attendance when the viewer cannot manage the interview', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(
      mockInterviewWithPendingParticipant,
    );

    render(
      <MemoryRouter initialEntries={['/interviews/iv-001']}>
        <Routes>
          <Route path="/interviews/:id" element={<InterviewDetailPage />} />
        </Routes>
      </MemoryRouter>,
    );

    await screen.findByTestId('ui14-interview-detail');
    expect(screen.queryByTestId('interview-attendance-card')).not.toBeInTheDocument();
  });
});
