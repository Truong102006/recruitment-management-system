import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { interviewsApi } from '../api/interviews.api';
import { InterviewRoomPage } from './interview-room-page';

vi.mock('../api/interviews.api');

function openRoom() {
  return render(
    <MemoryRouter initialEntries={['/interviews/iv-001/room']}>
      <Routes>
        <Route path="/interviews/:id/room" element={<InterviewRoomPage />} />
        <Route path="/interviews/:id" element={<p>Chi tiết phỏng vấn</p>} />
      </Routes>
    </MemoryRouter>,
  );
}

describe('InterviewRoomPage (UI15, FE25)', () => {
  beforeEach(() => {
    vi.resetAllMocks();
    vi.mocked(interviewsApi.getRoomToken).mockResolvedValue({
      domain: 'video.example.test',
      roomName: 'rms-test-room',
      token: 'mock-jwt',
      ttlSeconds: 300,
    });
  });

  it('uses the server grant to open a Jitsi iframe with device permissions', async () => {
    openRoom();
    const frame = await screen.findByTitle('Phòng phỏng vấn Jitsi');
    expect(frame).toHaveAttribute('src', 'https://video.example.test/rms-test-room?jwt=mock-jwt');
    expect(frame).toHaveAttribute('allow', expect.stringContaining('microphone'));
    expect(interviewsApi.getRoomToken).toHaveBeenCalledWith('iv-001');
  });

  it('displays a join failure and requests a fresh grant when retrying', async () => {
    vi.mocked(interviewsApi.getRoomToken).mockRejectedValueOnce(new Error('Phòng chưa mở'));
    openRoom();
    expect(await screen.findByRole('alert')).toHaveTextContent('Phòng chưa mở');
    expect(screen.queryByTitle('Phòng phỏng vấn Jitsi')).not.toBeInTheDocument();
    fireEvent.click(screen.getByRole('button', { name: 'Thử kết nối lại' }));
    expect(await screen.findByTitle('Phòng phỏng vấn Jitsi')).toBeInTheDocument();
    expect(interviewsApi.getRoomToken).toHaveBeenCalledTimes(2);
  });

  it('leaves without changing interview state', async () => {
    openRoom();
    await screen.findByTitle('Phòng phỏng vấn Jitsi');
    fireEvent.click(screen.getByTestId('leave-room-btn'));
    await waitFor(() => expect(screen.getByText('Chi tiết phỏng vấn')).toBeInTheDocument());
    expect(interviewsApi.respond).not.toHaveBeenCalled();
    expect(interviewsApi.recordAttendance).not.toHaveBeenCalled();
  });
});
