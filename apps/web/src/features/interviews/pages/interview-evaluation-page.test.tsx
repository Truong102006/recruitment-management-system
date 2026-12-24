import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import React from 'react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { InterviewEvaluationPage } from './interview-evaluation-page';
import { interviewsApi } from '../api/interviews.api';
import { apiClient, ApiException } from '../../../lib/http/api-client';
import type { DevInterviewItem } from '../../../lib/mocks/dev-mock-store';

vi.mock('../api/interviews.api');

const mockInterview: DevInterviewItem = {
  id: 'iv-001',
  applicationId: 'app-002',
  candidateName: 'Trần Thị Bình',
  candidateEmail: 'binh.tran@example.com',
  jobTitle: 'Backend Node.js Developer',
  startAt: '2026-10-25T09:00:00+07:00',
  endAt: '2026-10-25T10:00:00+07:00',
  durationMinutes: 60,
  status: 'COMPLETED',
  format: 'ONLINE',
  locationOrMeetingLink: 'https://meet.google.com/xyz-abcd-jkl',
  interviewers: [
    {
      userId: 'u-tech-lead',
      fullName: 'Võ Minh Trí (Tech Lead)',
      email: 'tri.vo@company.com',
    },
  ],
};

describe('InterviewEvaluationPage (UI22, UC13, BR13)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.mocked(interviewsApi.getInterviewDetail).mockResolvedValue(mockInterview);
  });

  afterEach(() => {
    vi.restoreAllMocks();
  });

  const renderComponent = (id = 'iv-001') =>
    render(
      <MemoryRouter initialEntries={[`/interviews/${id}/evaluation`]}>
        <Routes>
          <Route path="/interviews/:id/evaluation" element={<InterviewEvaluationPage />} />
          <Route path="/interviews" element={<div>Trang lịch phỏng vấn</div>} />
        </Routes>
      </MemoryRouter>,
    );

  it('renders interview header and mounts the UI22 scorecard from the evaluation API', async () => {
    const getSpy = vi.spyOn(apiClient, 'get').mockResolvedValue({
      editable: true,
      scorecard: null,
    });

    renderComponent();

    await waitFor(() => {
      expect(screen.getByText('Phiếu Đánh giá Phỏng vấn (UI22)')).toBeInTheDocument();
      expect(screen.getByText('Trần Thị Bình')).toBeInTheDocument();
      expect(screen.getByText('Backend Node.js Developer')).toBeInTheDocument();
      expect(screen.getByText('Võ Minh Trí (Tech Lead)')).toBeInTheDocument();
      expect(screen.getByText(/Bảo mật nghiệp vụ \(BR13\)/)).toBeInTheDocument();
    });

    expect(await screen.findByText('Phiếu đánh giá phỏng vấn')).toBeInTheDocument();
    expect(getSpy).toHaveBeenCalledWith(
      '/interviews/iv-001/evaluation',
      expect.objectContaining({ signal: expect.any(AbortSignal) }),
    );
    expect(screen.getByLabelText(/Kỹ thuật/)).toBeInTheDocument();
    expect(screen.getByLabelText(/Giao tiếp/)).toBeInTheDocument();
    expect(screen.getByLabelText(/Phù hợp/)).toBeInTheDocument();
    expect(screen.getByLabelText(/Khuyến nghị/)).toBeInTheDocument();
    expect(screen.getByLabelText(/Nhận xét nội bộ/)).toBeInTheDocument();
  });

  it('submits a new scorecard with PUT and shows the saved status', async () => {
    vi.spyOn(apiClient, 'get').mockResolvedValue({ editable: true, scorecard: null });
    const putSpy = vi.spyOn(apiClient, 'put').mockResolvedValue({
      technicalScore: 5,
      communicationScore: 4,
      fitScore: 4,
      recommendation: 'HIRE',
      note: 'Ứng viên nắm rất vững TypeScript và NestJS. Trả lời xuất sắc case study.',
      version: 1,
    });

    renderComponent();

    await screen.findByLabelText(/Kỹ thuật/);

    fireEvent.change(screen.getByLabelText(/Kỹ thuật/), { target: { value: '5' } });
    fireEvent.change(screen.getByLabelText(/Giao tiếp/), { target: { value: '4' } });
    fireEvent.change(screen.getByLabelText(/Phù hợp/), { target: { value: '4' } });
    fireEvent.change(screen.getByLabelText(/Khuyến nghị/), { target: { value: 'HIRE' } });
    fireEvent.change(screen.getByLabelText(/Nhận xét nội bộ/), {
      target: {
        value: 'Ứng viên nắm rất vững TypeScript và NestJS. Trả lời xuất sắc case study.',
      },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu phiếu đánh giá' }));

    await waitFor(() => {
      expect(putSpy).toHaveBeenCalledWith('/interviews/iv-001/evaluation', {
        technicalScore: 5,
        communicationScore: 4,
        fitScore: 4,
        recommendation: 'HIRE',
        note: 'Ứng viên nắm rất vững TypeScript và NestJS. Trả lời xuất sắc case study.',
      });
    });
    expect(await screen.findByText('Đã lưu phiếu đánh giá.')).toBeInTheDocument();
  });

  it('shows a read-only message when the scorecard is locked', async () => {
    vi.spyOn(apiClient, 'get').mockResolvedValue({
      editable: false,
      scorecard: {
        technicalScore: 3,
        communicationScore: 3,
        fitScore: 3,
        recommendation: 'HOLD',
        note: 'Đã chốt đánh giá trước đó.',
        version: 2,
      },
    });

    renderComponent();

    expect(await screen.findByText('Phiếu hiện không thể chỉnh sửa.')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Lưu phiếu đánh giá' })).toBeDisabled();
  });

  it('shows the API error when the interview cannot be loaded', async () => {
    vi.mocked(interviewsApi.getInterviewDetail).mockRejectedValueOnce(
      new ApiException(404, { message: 'Buổi phỏng vấn không tồn tại' }),
    );

    renderComponent();

    await waitFor(() => {
      expect(screen.getByText('Buổi phỏng vấn không tồn tại')).toBeInTheDocument();
    });
  });
});
