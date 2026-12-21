import type {
  CandidateApplicationDto,
  CompanyMemberDto,
  InterviewDetailDto,
  InterviewStatus,
} from '@rms/contracts/public';
import { apiClient } from '../../../lib/http/api-client';

interface Participant {
  userId: string;
  fullName: string;
  email: string;
  role: 'CANDIDATE' | 'INTERVIEWER';
  responseStatus: 'PENDING' | 'ACCEPTED' | 'DECLINED';
  attendanceStatus?: 'ATTENDED' | 'ABSENT' | 'NO_SHOW' | null;
}

export interface InterviewItem {
  id: string;
  applicationId: string;
  candidateName: string;
  jobTitle: string;
  startAt: string;
  endAt: string;
  status: InterviewStatus;
  durationMinutes: number;
  format: 'ONLINE' | 'IN_PERSON';
  locationOrMeetingLink: string;
  interviewers: { userId: string; fullName: string; email?: string }[];
  participants?: Participant[];
  version?: number;
  canRespond?: boolean;
  canManage?: boolean;
  canJoin?: boolean;
  cancelReason?: string | null;
  expiresAt?: string;
  replacesInterviewId?: string | null;
}

interface InterviewApiDetail extends InterviewDetailDto {
  jobTitle: string;
  canManage: boolean;
  canRespond: boolean;
  canJoin: boolean;
}

interface ScheduleInterviewPayload {
  applicationId: string;
  startAt: string;
  durationMinutes: number;
  interviewerIds: string[];
}

export interface SubmitEvaluationPayload {
  interviewerId: string;
  technicalScore: number;
  problemSolvingScore: number;
  cultureFitScore: number;
  recommendation: 'HIRE' | 'HOLD' | 'REJECT';
  note: string;
}

export interface InterviewRoomGrant {
  token: string;
  roomName: string;
  domain: string;
  ttlSeconds?: number;
}

function toInterviewItem(data: InterviewApiDetail): InterviewItem {
  const participants = data.participants.map((participant): Participant => ({
    userId: participant.userId,
    fullName: participant.fullName ?? '',
    email: participant.email ?? '',
    role: participant.participantRole,
    responseStatus: participant.response,
    attendanceStatus: participant.attendance === 'UNKNOWN' ? null : participant.attendance,
  }));
  return {
    id: data.id,
    applicationId: data.applicationId,
    candidateName:
      participants.find((participant) => participant.role === 'CANDIDATE')?.fullName ?? '',
    jobTitle: data.jobTitle,
    startAt: data.startAt,
    endAt: data.endAt,
    durationMinutes: (Date.parse(data.endAt) - Date.parse(data.startAt)) / 60000,
    status: data.status,
    format: 'ONLINE',
    locationOrMeetingLink: 'Jitsi',
    participants,
    interviewers: participants.filter((participant) => participant.role === 'INTERVIEWER'),
    version: data.version,
    canManage: data.canManage,
    canRespond: data.canRespond,
    canJoin: data.canJoin,
    cancelReason: data.cancelReason,
    expiresAt: data.expiresAt,
    replacesInterviewId: data.replacesInterviewId,
  };
}

function scheduleBody({
  startAt,
  durationMinutes,
  interviewerIds,
}: Omit<ScheduleInterviewPayload, 'applicationId'>) {
  return {
    startAt,
    endAt: new Date(Date.parse(startAt) + durationMinutes * 60000).toISOString(),
    interviewerIds,
  };
}

export const interviewsApi = {
  async getSchedulingOptions(companyId: string) {
    const getPage = (page: number) =>
      apiClient.get<{
        data: Array<CandidateApplicationDto & { jobTitle?: string }>;
        meta: { total: number };
      }>('/applications', { params: { companyId, page, pageSize: 100 } });
    const [first, members] = await Promise.all([
      getPage(1),
      apiClient.get<CompanyMemberDto[]>('/companies/' + companyId + '/members'),
    ]);
    const applications = [...first.data];
    for (let page = 2; page <= Math.ceil(first.meta.total / 100); page++) {
      applications.push(...(await getPage(page)).data);
    }
    return {
      applications: applications.filter(
        ({ status }) => status === 'SHORTLISTED' || status === 'INTERVIEW_SCHEDULED',
      ),
      members: members.filter((member) => member.active),
    };
  },

  async getInterviews(params?: {
    companyId?: string;
    from?: string;
    to?: string;
  }): Promise<InterviewItem[]> {
    return (await apiClient.get<InterviewApiDetail[]>('/interviews', { params })).map(
      toInterviewItem,
    );
  },

  async getInterviewDetail(id: string): Promise<InterviewItem> {
    return toInterviewItem(await apiClient.get<InterviewApiDetail>(`/interviews/${id}`));
  },

  async scheduleInterview(
    payload: ScheduleInterviewPayload,
    idempotencyKey = crypto.randomUUID(),
  ): Promise<InterviewItem> {
    return toInterviewItem(
      await apiClient.post<InterviewApiDetail>(
        `/applications/${payload.applicationId}/interviews`,
        scheduleBody(payload),
        { idempotencyKey },
      ),
    );
  },

  async respond(id: string, interviewVersion: number, response: 'ACCEPTED' | 'DECLINED') {
    return toInterviewItem(
      await apiClient.post<InterviewApiDetail>(`/interviews/${id}/respond`, {
        interviewVersion,
        response,
      }),
    );
  },

  async reschedule(
    id: string,
    interviewVersion: number,
    payload: Omit<ScheduleInterviewPayload, 'applicationId'>,
  ) {
    return toInterviewItem(
      await apiClient.post<InterviewApiDetail>(`/interviews/${id}/reschedule`, {
        ...scheduleBody(payload),
        interviewVersion,
      }),
    );
  },

  async cancel(id: string, interviewVersion: number, reason: string) {
    return toInterviewItem(
      await apiClient.post<InterviewApiDetail>(`/interviews/${id}/cancel`, {
        interviewVersion,
        reason,
      }),
    );
  },

  submitEvaluation(
    interviewId: string,
    payload: SubmitEvaluationPayload,
  ): Promise<{ success: true }> {
    return apiClient.post(`/interviews/${interviewId}/evaluation`, payload);
  },

  async recordAttendance(
    interviewId: string,
    participantId: string,
    status: 'ATTENDED' | 'ABSENT' | 'NO_SHOW',
  ): Promise<InterviewItem> {
    return toInterviewItem(
      await apiClient.post<InterviewApiDetail>(`/interviews/${interviewId}/attendance`, {
        participantId,
        status,
      }),
    );
  },

  async getRoomToken(interviewId: string): Promise<InterviewRoomGrant> {
    const { roomConfig, token, ttlSeconds } = await apiClient.post<{
      roomConfig: { domain: string; roomName: string };
      token: string;
      ttlSeconds: number;
    }>(`/interviews/${interviewId}/join`, {});
    return { ...roomConfig, token, ttlSeconds };
  },
};
