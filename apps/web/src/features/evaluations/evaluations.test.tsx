import React from 'react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { apiClient } from '../../lib/http/api-client';
import { EvaluationScorecard } from './evaluation-scorecard';
import { InterviewAttendance } from './interview-attendance';

afterEach(() => vi.restoreAllMocks());

describe('UI22 InterviewAttendance and EvaluationScorecard', () => {
  it('saves attendance, completes interview and calls onFinalized', async () => {
    const onFinalized = vi.fn();
    let saved = false;
    vi.spyOn(apiClient, 'get').mockImplementation(async () => ({
      id: 'int-1',
      version: 2,
      status: 'CONFIRMED',
      endAt: '2026-12-16T08:00:00Z',
      serverTime: '2026-12-16T09:00:00Z',
      participants: [
        {
          userId: 'cand-1',
          participantRole: 'CANDIDATE',
          attendance: saved ? 'ATTENDED' : 'UNKNOWN',
          attendanceReason: null,
          version: 1,
          hasScorecard: false,
        },
        ...(saved
          ? [
              {
                userId: 'reviewer',
                participantRole: 'INTERVIEWER',
                attendance: 'ATTENDED',
                version: 2,
                hasScorecard: true,
              },
            ]
          : []),
      ],
    }));
    const patch = vi.spyOn(apiClient, 'patch').mockImplementation(async () => {
      saved = true;
      return {};
    });
    const post = vi.spyOn(apiClient, 'post').mockResolvedValue({});

    render(
      <InterviewAttendance
        interviewId="int-1"
        participantNames={{ 'cand-1': 'Nguyễn Văn Ứng Viên' }}
        onFinalized={onFinalized}
      />,
    );

    await waitFor(() => expect(screen.getByText('Nguyễn Văn Ứng Viên')).toBeInTheDocument());

    expect(screen.queryByLabelText('Lý do vắng')).toBeNull();
    fireEvent.change(screen.getByLabelText('Điểm danh'), { target: { value: 'ABSENT' } });
    expect(screen.getByLabelText('Lý do vắng')).toBeRequired();
    expect(screen.getByRole('button', { name: 'Lưu điểm danh' })).toBeDisabled();
    fireEvent.click(screen.getByRole('button', { name: 'Hủy thay đổi' }));
    expect(screen.getByLabelText('Điểm danh')).toHaveValue('UNKNOWN');
    expect(patch).not.toHaveBeenCalled();
    expect(screen.getByRole('button', { name: 'Hoàn tất phỏng vấn' })).toBeDisabled();
    fireEvent.change(screen.getByLabelText('Điểm danh'), { target: { value: 'ATTENDED' } });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu điểm danh' }));

    await waitFor(() =>
      expect(patch).toHaveBeenCalledWith('/interviews/int-1/attendance', {
        participantId: 'cand-1',
        version: 1,
        attendance: 'ATTENDED',
        reason: '',
      }),
    );

    expect(await screen.findByText(/Đã lưu điểm danh cho/)).toBeInTheDocument();
    expect(screen.queryByText('Chốt vắng mặt')).toBeNull();
    await waitFor(() =>
      expect(screen.getByRole('button', { name: 'Hoàn tất phỏng vấn' })).toBeEnabled(),
    );
    fireEvent.click(screen.getByRole('button', { name: 'Hoàn tất phỏng vấn' }));
    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('/interviews/int-1/complete', { version: 2 }),
    );
    expect(onFinalized).toHaveBeenCalledTimes(1);
  });

  it('shows no-show when every interviewer is absent even if the candidate attended', async () => {
    vi.spyOn(apiClient, 'get').mockResolvedValue({
      id: 'all-absent',
      version: 1,
      status: 'CONFIRMED',
      endAt: '2026-12-16T10:00:00Z',
      serverTime: '2026-12-16T10:30:00Z',
      participants: [
        { userId: 'c', participantRole: 'CANDIDATE', attendance: 'ATTENDED', version: 1 },
        {
          userId: 'i',
          participantRole: 'INTERVIEWER',
          attendance: 'ABSENT',
          attendanceReason: 'Bận',
          version: 1,
        },
      ],
    });
    render(<InterviewAttendance interviewId="all-absent" />);
    expect(await screen.findByRole('button', { name: 'Chốt vắng mặt' })).toBeEnabled();
    expect(screen.getByRole('button', { name: 'Hoàn tất phỏng vấn' })).toBeDisabled();
  });

  it('submits no-show with reason and disables edits before endAt', async () => {
    vi.spyOn(apiClient, 'get').mockImplementation((path) => {
      if (path.includes('int-2')) {
        return Promise.resolve({
          id: 'int-2',
          version: 3,
          status: 'CONFIRMED',
          endAt: '2026-12-16T10:00:00Z',
          serverTime: '2026-12-16T10:35:00Z',
          participants: [
            {
              userId: 'c',
              participantRole: 'CANDIDATE',
              attendance: 'ABSENT',
              attendanceReason: 'Bận',
              version: 1,
              hasScorecard: false,
            },
          ],
        });
      }
      return Promise.resolve({
        id: 'int-3',
        version: 1,
        status: 'CONFIRMED',
        endAt: '2026-12-16T12:00:00Z',
        serverTime: '2026-12-16T10:00:00Z',
        participants: [],
      });
    });
    const post = vi.spyOn(apiClient, 'post').mockResolvedValue({});
    const onFinalized = vi.fn();

    const { rerender } = render(
      <InterviewAttendance interviewId="int-2" onFinalized={onFinalized} />,
    );

    await waitFor(() =>
      expect(screen.getByRole('button', { name: 'Chốt vắng mặt' })).not.toBeDisabled(),
    );

    fireEvent.change(screen.getByLabelText('Lý do chốt vắng mặt'), {
      target: { value: 'Ứng viên không tham gia sau 30 phút.' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Chốt vắng mặt' }));

    await waitFor(() =>
      expect(post).toHaveBeenCalledWith('/interviews/int-2/no-show', {
        version: 3,
        reason: 'Ứng viên không tham gia sau 30 phút.',
      }),
    );
    expect(onFinalized).toHaveBeenCalledTimes(1);

    rerender(<InterviewAttendance interviewId="int-3" onFinalized={onFinalized} />);
    await waitFor(() =>
      expect(screen.getByRole('button', { name: 'Hoàn tất phỏng vấn' })).toBeDisabled(),
    );
    expect(screen.queryByRole('button', { name: 'Chốt vắng mặt' })).toBeNull();
  });

  it('submits scorecard with existing version and locks non-editable scorecards', async () => {
    vi.spyOn(apiClient, 'get')
      .mockResolvedValueOnce({
        editable: true,
        scorecard: {
          technicalScore: 4,
          communicationScore: 4,
          fitScore: 5,
          recommendation: 'HOLD',
          note: 'Bản nháp cũ',
          version: 2,
        },
      })
      .mockResolvedValueOnce({
        editable: false,
        scorecard: {
          technicalScore: 5,
          communicationScore: 5,
          fitScore: 5,
          recommendation: 'HIRE',
          note: 'Đã chốt COMPLETED',
          version: 3,
        },
      });
    const put = vi.spyOn(apiClient, 'put').mockResolvedValue({
      technicalScore: 5,
      communicationScore: 4,
      fitScore: 5,
      recommendation: 'HIRE',
      note: 'Nắm vững kiến trúc backend.',
      version: 3,
    });

    const { rerender } = render(<EvaluationScorecard interviewId="int-1" />);

    await waitFor(() =>
      expect(screen.getByLabelText('Nhận xét nội bộ')).toHaveValue('Bản nháp cũ'),
    );

    fireEvent.change(screen.getByLabelText('Kỹ thuật'), { target: { value: '5' } });
    fireEvent.change(screen.getByLabelText('Khuyến nghị'), { target: { value: 'HIRE' } });
    fireEvent.change(screen.getByLabelText('Nhận xét nội bộ'), {
      target: { value: 'Nắm vững kiến trúc backend.' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Lưu phiếu đánh giá' }));

    await waitFor(() =>
      expect(screen.getByRole('status')).toHaveTextContent('Đã lưu phiếu đánh giá.'),
    );
    expect(put).toHaveBeenCalledWith('/interviews/int-1/evaluation', {
      technicalScore: 5,
      communicationScore: 4,
      fitScore: 5,
      recommendation: 'HIRE',
      note: 'Nắm vững kiến trúc backend.',
      version: 2,
    });

    rerender(<EvaluationScorecard interviewId="int-completed" />);
    await waitFor(() =>
      expect(screen.getByText('Phiếu hiện không thể chỉnh sửa.')).toBeInTheDocument(),
    );
    expect(screen.getByRole('button', { name: 'Lưu phiếu đánh giá' })).toBeDisabled();
  });
});
