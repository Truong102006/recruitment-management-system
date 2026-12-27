import { afterEach, describe, expect, it, vi } from 'vitest';
import { apiClient } from '../../../lib/http/api-client';
import { interviewsApi } from './interviews.api';

const detail = {
  id: 'iv-1',
  applicationId: 'app-1',
  jobTitle: 'Backend Node.js Developer',
  status: 'CONFIRMED',
  roomAccessState: 'ACTIVE',
  startAt: '2026-12-23T09:00:00.000Z',
  endAt: '2026-12-23T10:00:00.000Z',
  createdAt: '2026-12-22T09:00:00.000Z',
  expiresAt: '2026-12-23T09:30:00.000Z',
  replacesInterviewId: null,
  version: 2,
  cancelReason: null,
  outcomeReason: null,
  completedAt: null,
  cancelledAt: null,
  canManage: true,
  canRespond: false,
  canJoin: true,
  participants: [
    {
      userId: 'u-candidate',
      participantRole: 'CANDIDATE',
      response: 'ACCEPTED',
      respondedAt: '2026-12-22T10:00:00.000Z',
      attendance: 'UNKNOWN',
      attendanceReason: null,
      version: 0,
      fullName: 'Trần Thị Bình',
      email: 'binh@example.test',
    },
    {
      userId: 'u-interviewer',
      participantRole: 'INTERVIEWER',
      response: 'PENDING',
      respondedAt: null,
      attendance: 'ATTENDED',
      attendanceReason: null,
      version: 1,
      fullName: 'Võ Minh Trí',
      email: 'tri@example.test',
    },
  ],
};

afterEach(() => vi.restoreAllMocks());

describe('interviewsApi', () => {
  it('loads scheduling options across pages and keeps eligible applications and interviewers', async () => {
    const applications = [
      { applicationId: 'a1', jobId: 'j1', status: 'SHORTLISTED', jobTitle: 'Job 1' },
      { applicationId: 'a2', jobId: 'j1', status: 'SUBMITTED', jobTitle: 'Job 2' },
      { applicationId: 'a3', jobId: 'j1', status: 'INTERVIEW_SCHEDULED', jobTitle: 'Job 3' },
    ];
    const secondPage = [
      { applicationId: 'a4', jobId: 'j2', status: 'SHORTLISTED', jobTitle: 'Job 4' },
    ];
    const members = [
      { userId: 'm1', role: 'INTERVIEWER', active: true },
      { userId: 'm2', role: 'INTERVIEWER', active: false },
      { userId: 'm3', role: 'RECRUITER', active: true },
    ];
    const getSpy = vi
      .spyOn(apiClient, 'get')
      .mockResolvedValueOnce({ data: applications, meta: { total: 101 } })
      .mockResolvedValueOnce(members)
      .mockResolvedValueOnce({ data: secondPage, meta: { total: 101 } });

    const result = await interviewsApi.getSchedulingOptions('company-1');

    expect(getSpy).toHaveBeenNthCalledWith(1, '/applications', {
      params: { companyId: 'company-1', page: 1, pageSize: 100 },
    });
    expect(getSpy).toHaveBeenNthCalledWith(2, '/companies/company-1/members');
    expect(getSpy).toHaveBeenNthCalledWith(3, '/applications', {
      params: { companyId: 'company-1', page: 2, pageSize: 100 },
    });
    expect(result.applications.map((item) => item.applicationId)).toEqual(['a1', 'a3', 'a4']);
    expect(result.members).toEqual([members[0]]);
  });

  it('stops pagination after the first page when total fits in one page', async () => {
    vi.spyOn(apiClient, 'get')
      .mockResolvedValueOnce({ data: [], meta: { total: 1 } })
      .mockResolvedValueOnce([]);

    await expect(interviewsApi.getSchedulingOptions('company-2')).resolves.toEqual({
      applications: [],
      members: [],
    });
  });

  it('maps interview list and detail responses to UI items', async () => {
    const getSpy = vi
      .spyOn(apiClient, 'get')
      .mockResolvedValueOnce([detail])
      .mockResolvedValueOnce({ ...detail, canManage: false, participants: [] });

    const list = await interviewsApi.getInterviews({ companyId: 'company-1', from: '2026-12-23' });
    expect(getSpy).toHaveBeenNthCalledWith(1, '/interviews', {
      params: { companyId: 'company-1', from: '2026-12-23' },
    });
    expect(list[0]).toMatchObject({
      id: 'iv-1',
      candidateName: 'Trần Thị Bình',
      durationMinutes: 60,
      format: 'ONLINE',
      locationOrMeetingLink: 'Jitsi',
      version: 2,
      canManage: true,
      canRespond: false,
      canJoin: true,
    });
    expect(list[0]?.participants).toEqual([
      expect.objectContaining({ role: 'CANDIDATE', attendanceStatus: null }),
      expect.objectContaining({ role: 'INTERVIEWER', attendanceStatus: 'ATTENDED' }),
    ]);
    expect(list[0]?.interviewers).toEqual([
      expect.objectContaining({ userId: 'u-interviewer', fullName: 'Võ Minh Trí' }),
    ]);

    const empty = await interviewsApi.getInterviewDetail('iv-1');
    expect(getSpy).toHaveBeenNthCalledWith(2, '/interviews/iv-1');
    expect(empty).toMatchObject({ candidateName: '', canManage: false, interviewers: [] });
  });

  it('schedules, responds, reschedules, cancels and requests a room token on canonical routes', async () => {
    const postSpy = vi.spyOn(apiClient, 'post').mockResolvedValue(detail);

    const created = await interviewsApi.scheduleInterview(
      {
        applicationId: 'app-1',
        startAt: '2026-12-23T09:00:00.000Z',
        durationMinutes: 45,
        interviewerIds: ['u-interviewer'],
      },
      '00000000-0000-4000-8000-000000000001',
    );
    expect(created.id).toBe('iv-1');
    expect(postSpy).toHaveBeenNthCalledWith(
      1,
      '/applications/app-1/interviews',
      {
        startAt: '2026-12-23T09:00:00.000Z',
        endAt: '2026-12-23T09:45:00.000Z',
        interviewerIds: ['u-interviewer'],
      },
      { idempotencyKey: '00000000-0000-4000-8000-000000000001' },
    );
    await interviewsApi.respond('iv-1', 2, 'ACCEPTED');
    expect(postSpy).toHaveBeenNthCalledWith(2, '/interviews/iv-1/respond', {
      interviewVersion: 2,
      response: 'ACCEPTED',
    });

    await interviewsApi.reschedule('iv-1', 3, {
      startAt: '2026-12-24T09:00:00.000Z',
      durationMinutes: 60,
      interviewerIds: ['u-interviewer'],
    });
    expect(postSpy).toHaveBeenNthCalledWith(3, '/interviews/iv-1/reschedule', {
      startAt: '2026-12-24T09:00:00.000Z',
      endAt: '2026-12-24T10:00:00.000Z',
      interviewerIds: ['u-interviewer'],
      interviewVersion: 3,
    });

    await interviewsApi.cancel('iv-1', 4, 'Ứng viên bận');
    expect(postSpy).toHaveBeenNthCalledWith(4, '/interviews/iv-1/cancel', {
      interviewVersion: 4,
      reason: 'Ứng viên bận',
    });

    postSpy.mockResolvedValueOnce({
      roomConfig: { domain: 'meet.example.test', roomName: 'rms-room' },
      token: 'jwt-token',
      ttlSeconds: 300,
    });
    await expect(interviewsApi.getRoomToken('iv-1')).resolves.toEqual({
      domain: 'meet.example.test',
      roomName: 'rms-room',
      token: 'jwt-token',
      ttlSeconds: 300,
    });
    expect(postSpy).toHaveBeenNthCalledWith(5, '/interviews/iv-1/join', {});
  });
});
