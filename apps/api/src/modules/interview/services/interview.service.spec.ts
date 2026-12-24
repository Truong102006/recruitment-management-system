import { Prisma } from '@prisma/client';
import type { Actor, ApplicationContext } from '../../../../../../libs/contracts/backend';
import type {
  InterviewDetailDto,
  InterviewParticipantDto,
} from '../../../../../../libs/contracts/public';
import type { TransactionContext } from '../../../../../../libs/platform/database/unit-of-work';
import { InterviewPolicy } from '../policies/interview.policy';
import type { InterviewAccess, InterviewRow } from '../repositories/prisma-interview.repository';
import { InterviewService } from './interview.service';

const now = new Date('2026-10-01T09:00:00Z');
const startAt = new Date('2026-10-01T09:05:00Z');
const endAt = new Date('2026-10-01T09:35:00Z');
const recruiter: Actor = { userId: 'recruiter', roles: ['RECRUITER'], sessionId: 's-r' };
const candidate: Actor = { userId: 'candidate', roles: ['CANDIDATE'], sessionId: 's-c' };
const interviewer: Actor = { userId: 'interviewer', roles: ['INTERVIEWER'], sessionId: 's-i' };
const outsider: Actor = { userId: 'outsider', roles: ['CANDIDATE'], sessionId: 's-o' };
const application: ApplicationContext = {
  applicationId: 'app',
  jobId: 'job',
  companyId: 'company',
  candidateId: candidate.userId,
  version: 2,
  status: 'SHORTLISTED',
};
const schedule = {
  startAt: startAt.toISOString(),
  endAt: endAt.toISOString(),
  interviewerIds: [interviewer.userId],
};
const tx = { id: 'interview-test-transaction' } as TransactionContext;

function participant(
  actor: Actor,
  participantRole: InterviewParticipantDto['participantRole'],
  response: InterviewParticipantDto['response'] = 'PENDING',
): InterviewParticipantDto {
  return {
    userId: actor.userId,
    participantRole,
    response,
    respondedAt: null,
    attendance: 'UNKNOWN',
    attendanceReason: 'Private',
    version: 0,
    email: actor.userId + '@example.test',
  };
}

function row(overrides: Partial<InterviewRow> = {}): InterviewRow {
  return {
    id: 'interview',
    applicationId: 'app',
    jobTitle: 'Engineer',
    createdBy: recruiter.userId,
    startAt,
    endAt,
    status: 'PROPOSED',
    roomKey: 'test-room',
    providerRoomId: null,
    cancelReason: null,
    outcomeReason: 'Private outcome',
    replacesInterviewId: null,
    expiresAt: startAt,
    accessGeneration: 1,
    roomAccessState: 'ACTIVE',
    completedAt: null,
    cancelledAt: null,
    cancelledBy: null,
    version: 3,
    createdAt: now,
    updatedAt: now,
    ...overrides,
  };
}

const draft = row();
const confirmed = row({ status: 'CONFIRMED' });
const accepted = { response: 'ACCEPTED', interviewVersion: 3 } as const;
const initialParticipants = [
  participant(candidate, 'CANDIDATE'),
  participant(interviewer, 'INTERVIEWER'),
];

function access(userId: string, overrides: Partial<InterviewAccess> = {}): InterviewAccess {
  return {
    operational: true,
    recruiter: userId === recruiter.userId,
    candidate: userId === candidate.userId,
    interviewer: userId === interviewer.userId,
    ...overrides,
  };
}

function detail(
  interview: InterviewRow,
  participants: InterviewParticipantDto[],
): InterviewDetailDto & { jobTitle: string } {
  return {
    id: interview.id,
    applicationId: interview.applicationId,
    jobTitle: interview.jobTitle,
    status: interview.status,
    roomAccessState: interview.roomAccessState,
    startAt: interview.startAt.toISOString(),
    endAt: interview.endAt.toISOString(),
    createdAt: interview.createdAt.toISOString(),
    expiresAt: interview.expiresAt.toISOString(),
    replacesInterviewId: interview.replacesInterviewId,
    version: interview.version,
    cancelReason: interview.cancelReason,
    outcomeReason: interview.outcomeReason,
    completedAt: null,
    cancelledAt: null,
    participants,
  };
}

function rawError(code: string, prismaCode = 'P2010') {
  return new Prisma.PrismaClientKnownRequestError('query failed', {
    code: prismaCode,
    clientVersion: 'test',
    meta: { code },
  });
}

function harness(interview = draft) {
  const records = new Map([[interview.id, interview]]);
  const repo = {
    applicationScope: jest.fn().mockResolvedValue(application),
    access: jest.fn((_company: string, userId: string): Promise<InterviewAccess | null> =>
      Promise.resolve(access(userId)),
    ),
    findVisibleIds: jest.fn().mockResolvedValue([]),
    findById: jest.fn((id: string) => Promise.resolve(records.get(id) ?? null)),
    findDetail: jest.fn((id: string) => {
      const record = records.get(id);
      return Promise.resolve(record ? detail(record, initialParticipants) : null);
    }),
    findParticipants: jest.fn().mockResolvedValue(initialParticipants),
    now: jest.fn().mockResolvedValue(now),
    lock: jest.fn().mockResolvedValue(undefined),
    pendingReplacement: jest.fn().mockResolvedValue(null),
    expireProposal: jest.fn().mockResolvedValue(true),
    createProposed: jest.fn().mockResolvedValue(interview.id),
    updateParticipantResponse: jest.fn().mockResolvedValue(true),
    recordResponse: jest.fn().mockResolvedValue(true),
    createReservations: jest.fn().mockResolvedValue(undefined),
    confirmInterview: jest.fn().mockResolvedValue({ success: true, newVersion: 4 }),
    cancelInterview: jest.fn().mockResolvedValue({ success: true, newVersion: 4 }),
    releaseReservations: jest.fn().mockResolvedValue(2),
    getEvidence: jest.fn().mockResolvedValue({ applicationId: 'app', transactionId: tx.id }),
  };
  const applications = {
    getSchedulingContext: jest.fn().mockResolvedValue(application),
    onInterviewConfirmed: jest.fn().mockResolvedValue(undefined),
    onInterviewsCancelled: jest.fn().mockResolvedValue(undefined),
    markInterviewed: jest.fn(),
  };
  const outbox = { append: jest.fn().mockResolvedValue(undefined) };
  const audit = { write: jest.fn().mockResolvedValue(undefined) };
  const idempotency = {
    claim: jest.fn().mockResolvedValue({ kind: 'claimed' }),
    complete: jest.fn().mockResolvedValue(undefined),
  };
  const video = {
    issueJoinGrant: jest.fn().mockResolvedValue({
      domain: 'video.example.test',
      roomName: 'interview-room',
      token: 'test-token',
    }),
    revoke: jest.fn(),
  };
  const notifications = { createNotification: jest.fn().mockResolvedValue(undefined) };
  const service = new InterviewService(
    { run: (work) => work(tx) },
    repo as unknown as ConstructorParameters<typeof InterviewService>[1],
    new InterviewPolicy(),
    applications,
    outbox,
    audit,
    idempotency as unknown as ConstructorParameters<typeof InterviewService>[6],
    video,
    notifications as unknown as ConstructorParameters<typeof InterviewService>[8],
  );
  const event = (type: string) => expect.objectContaining({ eventType: type });
  const othersAccepted = () =>
    repo.findParticipants.mockResolvedValue([
      initialParticipants[0],
      participant(interviewer, 'INTERVIEWER', 'ACCEPTED'),
    ]);
  return {
    service,
    repo,
    records,
    applications,
    outbox,
    audit,
    idempotency,
    video,
    notifications,
    event,
    othersAccepted,
  };
}

describe('InterviewService', () => {
  describe('list and detail', () => {
    it('returns only visible results and includes recruiter management data', async () => {
      const { service, repo } = harness();
      repo.findVisibleIds.mockResolvedValue([
        { id: draft.id, recruiter: true, participant: false, operational: true },
        { id: 'other', recruiter: false, participant: false, operational: true },
      ]);
      const rows = await service.list(recruiter, {
        companyId: 'company',
        from: now.toISOString(),
        to: endAt.toISOString(),
      });
      expect(rows).toHaveLength(1);
      expect(rows[0]).toMatchObject({ canManage: true, outcomeReason: draft.outcomeReason });
      expect(repo.findVisibleIds).toHaveBeenCalledWith(
        recruiter.userId,
        expect.objectContaining({ from: now, to: endAt }),
        tx,
      );
    });

    it('lets a candidate query their application and redacts another participant', async () => {
      const { service, repo } = harness();
      repo.findVisibleIds.mockResolvedValue([
        { id: draft.id, recruiter: false, participant: true, operational: true },
      ]);
      const [item] = await service.list(candidate, {}, 'app');
      expect(item).toMatchObject({
        canManage: false,
        canJoin: true,
        canRespond: true,
        outcomeReason: null,
      });
      expect(item!.participants[0]).toHaveProperty('email', 'candidate@example.test');
      expect(item!.participants[1]).not.toHaveProperty('email');
      expect(item!.participants[1]).not.toHaveProperty('attendanceReason');
    });

    it('allows assigned interviewers to list interviews for an application', async () => {
      const { service, repo } = harness();
      repo.findVisibleIds.mockResolvedValue([
        { id: draft.id, recruiter: false, participant: true, operational: true },
      ]);
      await expect(service.list(interviewer, {}, 'app')).resolves.toHaveLength(1);
    });

    it('rejects unknown applications, outsiders, unassigned interviewers and inverted ranges', async () => {
      const { service, repo } = harness();
      await expect(service.list(outsider, {}, 'app')).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      await expect(service.list(interviewer, {}, 'app')).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      await expect(
        service.list(recruiter, { from: endAt.toISOString(), to: now.toISOString() }),
      ).rejects.toMatchObject({ code: 'VALIDATION_FAILED' });
      repo.applicationScope.mockResolvedValue(null);
      await expect(service.list(candidate, {}, 'app')).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
    });

    it('exposes capabilities by assignment and company status', async () => {
      const { service, repo } = harness(confirmed);
      await expect(service.detail(recruiter, draft.id)).resolves.toMatchObject({
        canManage: true,
        canJoin: false,
      });
      await expect(service.detail(interviewer, draft.id)).resolves.toMatchObject({
        canManage: false,
        canJoin: true,
      });
      repo.access.mockResolvedValue(access(candidate.userId, { operational: false }));
      await expect(service.detail(candidate, draft.id)).resolves.toMatchObject({
        canJoin: false,
        canRespond: false,
      });
    });

    it('hides details from an unrelated or inactive user', async () => {
      const { service, repo } = harness();
      await expect(service.detail(outsider, draft.id)).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      repo.access.mockResolvedValue(null);
      await expect(service.detail(candidate, draft.id)).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      await expect(service.detail(recruiter, 'missing')).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
    });
  });

  describe('propose and reschedule', () => {
    it('proposes with a normalized panel and records the response identity in the same transaction', async () => {
      const { service, repo, outbox, audit, idempotency, event } = harness();
      await expect(
        service.propose(recruiter, 'app', { ...schedule, interviewerIds: ['INTERVIEWER'] }, 'req'),
      ).resolves.toMatchObject({ status: 'PROPOSED' });
      expect(repo.createProposed).toHaveBeenCalledWith(
        expect.objectContaining({ interviewerIds: ['interviewer'], expiresAt: startAt }),
        tx,
      );
      expect(repo.createReservations).not.toHaveBeenCalled();
      expect(outbox.append).toHaveBeenCalledWith(event('interview.proposed'), tx);
      expect(audit.write).toHaveBeenCalledWith(
        expect.objectContaining({ actorId: recruiter.userId }),
        tx,
      );
      expect(idempotency.complete).toHaveBeenCalledWith(
        expect.objectContaining({ key: 'req' }),
        { resourceId: draft.id, responseCode: 201 },
        tx,
      );
    });

    it.each([undefined, ' key', 'x'.repeat(101)])(
      'rejects invalid idempotency keys (%s)',
      (key) => {
        const { service } = harness();
        expect(() => service.propose(recruiter, 'app', schedule, key)).toThrow('Idempotency-Key');
      },
    );

    it.each([
      ['conflict', 'KEY_CONFLICT'],
      ['in_progress', 'REQUEST_IN_PROGRESS'],
    ])('rejects an idempotency %s', async (kind, code) => {
      const { service, idempotency, repo } = harness();
      idempotency.claim.mockResolvedValue({ kind });
      await expect(service.propose(recruiter, 'app', schedule, 'req')).rejects.toMatchObject({
        code,
      });
      expect(repo.createProposed).not.toHaveBeenCalled();
    });

    it('returns an idempotent replay without new writes', async () => {
      const { service, repo, idempotency, outbox } = harness();
      idempotency.claim.mockResolvedValue({ kind: 'replay', resourceId: draft.id });
      await expect(service.propose(recruiter, 'app', schedule, 'req')).resolves.toMatchObject({
        id: draft.id,
      });
      expect(repo.createProposed).not.toHaveBeenCalled();
      expect(outbox.append).not.toHaveBeenCalled();
    });

    it.each([
      [candidate.userId, { candidate: false }, 'STATE_CONFLICT'],
      [interviewer.userId, { interviewer: false }, 'VALIDATION_FAILED'],
    ] as const)('rejects an unavailable participant (%s)', async (unavailable, changes, code) => {
      const { service, repo } = harness();
      repo.access.mockImplementation((_company, id) =>
        Promise.resolve(access(id, id === unavailable ? changes : {})),
      );
      await expect(service.propose(recruiter, 'app', schedule, 'req')).rejects.toMatchObject({
        code,
      });
      expect(repo.createProposed).not.toHaveBeenCalled();
    });

    it('proposes a replacement without releasing the old slot and uses the earlier start as expiration', async () => {
      const { service, repo } = harness(confirmed);
      const replacement = {
        ...schedule,
        startAt: '2026-10-01T10:05:00Z',
        endAt: '2026-10-01T10:35:00Z',
      };
      await service.reschedule(recruiter, confirmed.id, { ...replacement, interviewVersion: 3 });
      expect(repo.createProposed).toHaveBeenCalledWith(
        expect.objectContaining({ replacesInterviewId: confirmed.id, expiresAt: startAt }),
        tx,
      );
      expect(repo.releaseReservations).not.toHaveBeenCalled();
    });

    it.each([draft, row({ status: 'CONFIRMED', startAt: now })])(
      'rejects replacement of an ineligible interview',
      async (original) => {
        const { service } = harness(original);
        await expect(
          service.reschedule(recruiter, original.id, { ...schedule, interviewVersion: 3 }),
        ).rejects.toMatchObject({ code: 'STATE_CONFLICT' });
      },
    );

    it('rejects an active replacement and expires a stale replacement before creating another', async () => {
      const { service, repo, records, outbox, event } = harness(confirmed);
      repo.pendingReplacement.mockResolvedValue('replacement');
      records.set('replacement', row({ id: 'replacement' }));
      await expect(
        service.reschedule(recruiter, confirmed.id, { ...schedule, interviewVersion: 3 }),
      ).rejects.toMatchObject({ code: 'STATE_CONFLICT' });
      records.set('replacement', row({ id: 'replacement', expiresAt: now }));
      await service.reschedule(recruiter, confirmed.id, { ...schedule, interviewVersion: 3 });
      expect(repo.expireProposal).toHaveBeenCalledWith('replacement', 3, tx);
      expect(outbox.append).toHaveBeenCalledWith(event('interview.expired'), tx);
    });

    it('does not emit a duplicate expiration if another writer already expired the proposal', async () => {
      const { service, repo, records, outbox } = harness(confirmed);
      repo.pendingReplacement.mockResolvedValue('replacement');
      records.set('replacement', row({ id: 'replacement', expiresAt: now }));
      repo.expireProposal.mockResolvedValue(false);
      await service.reschedule(recruiter, confirmed.id, { ...schedule, interviewVersion: 3 });
      expect(outbox.append).toHaveBeenCalledTimes(1);
    });
  });

  describe('respond and confirm', () => {
    it('records a non-final acceptance without holding reservations', async () => {
      const { service, repo, outbox, event } = harness();
      await service.respond(candidate, draft.id, accepted);
      expect(repo.recordResponse).toHaveBeenCalledWith(draft.id, 'ACCEPTED', 3, tx);
      expect(repo.createReservations).not.toHaveBeenCalled();
      expect(outbox.append).toHaveBeenCalledWith(event('interview.responded'), tx);
    });

    it('notifies the organizer when a participant declines', async () => {
      const { service, repo, outbox, notifications } = harness();
      await service.respond(candidate, draft.id, { ...accepted, response: 'DECLINED' });
      const emitted = outbox.append.mock.calls[0]![0];
      expect(notifications.createNotification).toHaveBeenCalledWith(
        expect.objectContaining({ userId: recruiter.userId, eventId: emitted.eventId }),
        tx,
      );
      expect(repo.confirmInterview).not.toHaveBeenCalled();
    });

    it('confirms the final acceptance and separates organizer authority from responder audit', async () => {
      const { service, repo, applications, outbox, audit, event, othersAccepted } = harness();
      othersAccepted();
      await service.respond(candidate, draft.id, accepted);
      expect(repo.createReservations).toHaveBeenCalledWith(
        [
          { interviewId: draft.id, userId: candidate.userId, startAt, endAt },
          { interviewId: draft.id, userId: interviewer.userId, startAt, endAt },
        ],
        tx,
      );
      expect(applications.onInterviewConfirmed).toHaveBeenCalledWith(
        expect.objectContaining({
          actor: expect.objectContaining({ userId: recruiter.userId }),
          expectedVersion: 2,
        }),
        tx,
      );
      expect(outbox.append).toHaveBeenCalledWith(event('interview.confirmed'), tx);
      expect(audit.write).toHaveBeenCalledWith(
        expect.objectContaining({ action: 'interview.confirmed', actorId: candidate.userId }),
        tx,
      );
    });

    it('releases the original reservation before reserving the replacement', async () => {
      const replacement = row({ replacesInterviewId: 'original' });
      const { service, repo, records, outbox, event, othersAccepted } = harness(replacement);
      records.set('original', row({ id: 'original', status: 'CONFIRMED' }));
      othersAccepted();
      await service.respond(candidate, replacement.id, accepted);
      expect(repo.cancelInterview).toHaveBeenCalledWith(
        'original',
        'RESCHEDULED',
        candidate.userId,
        3,
        tx,
      );
      expect(repo.releaseReservations.mock.invocationCallOrder[0]).toBeLessThan(
        repo.createReservations.mock.invocationCallOrder[0]!,
      );
      expect(outbox.append).toHaveBeenCalledWith(event('interview.rescheduled'), tx);
      expect(outbox.append).toHaveBeenCalledWith(event('interview.room_revoke_requested'), tx);
    });

    it.each([
      row({ id: 'original', status: 'CANCELLED' }),
      row({ id: 'original', status: 'CONFIRMED', startAt: now }),
      row({ id: 'original', status: 'CONFIRMED', applicationId: 'other' }),
    ])('rejects final acceptance if the original can no longer be replaced', async (original) => {
      const { service, repo, records, othersAccepted } = harness(
        row({ replacesInterviewId: original.id }),
      );
      records.set(original.id, original);
      othersAccepted();
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'STATE_CONFLICT',
      });
      expect(repo.createReservations).not.toHaveBeenCalled();
    });

    it.each([confirmed, row({ expiresAt: now })])(
      'rejects a closed proposal',
      async (interview) => {
        const { service, repo } = harness(interview);
        await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
          code: 'STATE_CONFLICT',
        });
        expect(repo.updateParticipantResponse).not.toHaveBeenCalled();
      },
    );

    it('rejects stale versions and repeat responses before writing', async () => {
      const { service, repo } = harness();
      await expect(
        service.respond(candidate, draft.id, { ...accepted, interviewVersion: 2 }),
      ).rejects.toMatchObject({ code: 'VERSION_CONFLICT' });
      repo.findParticipants.mockResolvedValue([participant(candidate, 'CANDIDATE', 'ACCEPTED')]);
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'STATE_CONFLICT',
      });
      expect(repo.updateParticipantResponse).not.toHaveBeenCalled();
    });

    it('rejects a revoked organizer before reserving a final acceptance', async () => {
      const { service, repo, othersAccepted } = harness();
      othersAccepted();
      repo.access.mockImplementation((_company, id) =>
        Promise.resolve(access(id, { recruiter: false })),
      );
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'ACTION_FORBIDDEN',
      });
      expect(repo.createReservations).not.toHaveBeenCalled();
    });

    it('handles disappeared records and conflicting writes', async () => {
      const { service, repo, othersAccepted } = harness();
      await expect(service.respond(candidate, 'missing', accepted)).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      repo.updateParticipantResponse.mockResolvedValueOnce(false);
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'RESOURCE_NOT_FOUND',
      });
      repo.recordResponse.mockResolvedValueOnce(false);
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'STATE_CONFLICT',
      });
      othersAccepted();
      repo.confirmInterview.mockResolvedValue({ success: false });
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({
        code: 'STATE_CONFLICT',
      });
    });

    it.each([
      ['23P01', 'TIME_CONFLICT'],
      ['23505', 'STATE_CONFLICT'],
    ])('maps PostgreSQL conflict %s', async (dbCode, code) => {
      const { service, repo, applications, outbox, othersAccepted } = harness();
      othersAccepted();
      repo.createReservations.mockRejectedValue(rawError(dbCode));
      await expect(service.respond(candidate, draft.id, accepted)).rejects.toMatchObject({ code });
      expect(applications.onInterviewConfirmed).not.toHaveBeenCalled();
      expect(outbox.append).not.toHaveBeenCalledWith(
        expect.objectContaining({ eventType: 'interview.confirmed' }),
        tx,
      );
    });

    it.each([rawError('XX000'), rawError('23P01', 'P2028')])(
      'propagates unrelated database errors',
      async (error) => {
        const { service, repo } = harness();
        repo.createProposed.mockRejectedValue(error);
        await expect(service.propose(recruiter, 'app', schedule, 'req')).rejects.toBe(error);
      },
    );
  });

  describe('cancel', () => {
    const cancel = { interviewVersion: 3, reason: ' Recruiter requested ' };

    it('cancels a pending replacement and sends the cancellation evidence in the same transaction', async () => {
      const { service, repo, records, applications, outbox, event } = harness(confirmed);
      applications.getSchedulingContext.mockResolvedValue({
        ...application,
        status: 'INTERVIEW_SCHEDULED',
      });
      repo.pendingReplacement.mockResolvedValue('replacement');
      records.set('replacement', row({ id: 'replacement', replacesInterviewId: confirmed.id }));
      await service.cancel(recruiter, confirmed.id, cancel);
      expect(repo.cancelInterview).toHaveBeenNthCalledWith(
        1,
        'replacement',
        'ORIGINAL_CANCELLED',
        recruiter.userId,
        3,
        tx,
      );
      expect(repo.cancelInterview).toHaveBeenNthCalledWith(
        2,
        confirmed.id,
        'Recruiter requested',
        recruiter.userId,
        3,
        tx,
      );
      expect(applications.onInterviewsCancelled).toHaveBeenCalledWith(
        expect.objectContaining({
          interviewIds: [confirmed.id],
          evidence: { applicationId: 'app', transactionId: tx.id },
        }),
        tx,
      );
      expect(outbox.append).toHaveBeenCalledWith(event('interview.room_revoke_requested'), tx);
    });

    it('cancels a proposal without applying a confirmed-interview transition', async () => {
      const { service, repo, applications, records, outbox } = harness();
      repo.pendingReplacement.mockResolvedValue('replacement');
      records.set('replacement', row({ id: 'replacement', status: 'EXPIRED' }));
      await service.cancel(recruiter, draft.id, cancel);
      expect(repo.cancelInterview).toHaveBeenCalledTimes(1);
      expect(applications.onInterviewsCancelled).not.toHaveBeenCalled();
      expect(outbox.append).toHaveBeenCalledTimes(1);
    });

    it.each([row({ startAt: now }), row({ status: 'COMPLETED' })])(
      'rejects cancellation of a started or closed interview',
      async (interview) => {
        const { service, repo } = harness(interview);
        await expect(service.cancel(recruiter, draft.id, cancel)).rejects.toMatchObject({
          code: 'STATE_CONFLICT',
        });
        expect(repo.cancelInterview).not.toHaveBeenCalled();
      },
    );

    it('rejects a conflicting cancellation before releasing reservations', async () => {
      const { service, repo } = harness(confirmed);
      repo.cancelInterview.mockResolvedValue({ success: false });
      await expect(service.cancel(recruiter, draft.id, cancel)).rejects.toMatchObject({
        code: 'STATE_CONFLICT',
      });
      expect(repo.releaseReservations).not.toHaveBeenCalled();
    });
  });

  describe('join', () => {
    it('returns a short-lived grant for an eligible participant', async () => {
      const { service, video } = harness(confirmed);
      await expect(service.join(candidate, confirmed.id)).resolves.toEqual({
        roomConfig: { domain: 'video.example.test', roomName: 'interview-room' },
        token: 'test-token',
        expiresAt: startAt.toISOString(),
        ttlSeconds: 300,
      });
      expect(video.issueJoinGrant).toHaveBeenCalledWith(
        expect.objectContaining({
          interviewId: confirmed.id,
          userId: candidate.userId,
          accessGeneration: 1,
        }),
      );
    });

    it.each<{ actor: Actor; changes: Partial<InterviewAccess>; reason: string }>([
      { actor: outsider, changes: {}, reason: 'outsider' },
      { actor: candidate, changes: { operational: false }, reason: 'suspended company' },
      { actor: candidate, changes: { candidate: false }, reason: 'inactive candidate' },
      { actor: interviewer, changes: { interviewer: false }, reason: 'inactive interviewer' },
    ])('denies room grants for $reason', async ({ actor, changes }) => {
      const { service, repo, video } = harness(confirmed);
      repo.access.mockResolvedValue(access(actor.userId, changes));
      await expect(service.join(actor, confirmed.id)).rejects.toMatchObject({
        code: 'ACTION_FORBIDDEN',
      });
      expect(video.issueJoinGrant).not.toHaveBeenCalled();
    });

    it('denies revoked rooms and maps a failed provider request without leaking details', async () => {
      const revoked = harness(row({ status: 'CONFIRMED', roomAccessState: 'REVOKED' }));
      await expect(revoked.service.join(candidate, confirmed.id)).rejects.toMatchObject({
        code: 'ACTION_FORBIDDEN',
      });
      const { service, video } = harness(confirmed);
      video.issueJoinGrant.mockRejectedValue(new Error('private provider details'));
      await expect(service.join(interviewer, confirmed.id)).rejects.toMatchObject({
        code: 'VIDEO_UNAVAILABLE',
        message: 'Video room is unavailable',
      });
    });

    it('fails closed in production if Jitsi configuration is incomplete', async () => {
      const environment = jest.replaceProperty(process, 'env', { NODE_ENV: 'production' });
      try {
        const { service, video } = harness(confirmed);
        await expect(service.join(candidate, confirmed.id)).rejects.toMatchObject({
          code: 'VIDEO_UNAVAILABLE',
        });
        expect(video.issueJoinGrant).not.toHaveBeenCalled();
      } finally {
        environment.restore();
      }
    });

    it('issues a grant in production when Jitsi configuration is complete', async () => {
      const environment = jest.replaceProperty(process, 'env', {
        NODE_ENV: 'production',
        JITSI_DOMAIN: 'meet.example.test',
        JITSI_APP_ID: 'rms',
        JITSI_APP_SECRET: 'test-secret',
      });
      try {
        const { service, video } = harness(confirmed);
        await expect(service.join(candidate, confirmed.id)).resolves.toMatchObject({
          token: 'test-token',
        });
        expect(video.issueJoinGrant).toHaveBeenCalled();
      } finally {
        environment.restore();
      }
    });
  });
});
