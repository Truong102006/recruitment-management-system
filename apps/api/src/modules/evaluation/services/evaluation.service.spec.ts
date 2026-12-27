import type { Prisma } from '@prisma/client';
import type { Actor, InterviewEvidence } from '../../../../../../libs/contracts/backend';
import { ManagedUnitOfWork } from '../../../../../../libs/platform/database/unit-of-work';
import type { PrismaInterviewRepository } from '../../interview/repositories/prisma-interview.repository';
import type { ScorecardDto } from '../dto/evaluation.dto';
import type { EvaluationPolicy } from '../policies/evaluation.policy';
import type { EvaluationRepository } from '../repositories/evaluation.repository';
import { EvaluationService } from './evaluation.service';

const recruiter: Actor = { userId: 'recruiter', sessionId: 'session-r', roles: ['RECRUITER'] };
const interviewer: Actor = {
  userId: 'interviewer',
  sessionId: 'session-i',
  roles: ['INTERVIEWER'],
};
const now = new Date('2026-12-15T03:30:00Z');
const endAt = new Date('2026-12-15T03:00:00Z');
const scope = {
  id: 'application',
  companyId: 'company',
  status: 'INTERVIEW_SCHEDULED',
  version: 4,
};
const room = {
  id: 'interview',
  applicationId: scope.id,
  status: 'CONFIRMED',
  version: 3,
  endAt,
  accessGeneration: 1,
};
const candidate = {
  userId: 'candidate',
  participantRole: 'CANDIDATE',
  attendance: 'ATTENDED',
  attendanceReason: null,
  hasScorecard: false,
  version: 2,
};
const reviewer = {
  ...candidate,
  userId: interviewer.userId,
  participantRole: 'INTERVIEWER',
  hasScorecard: true,
};
const score: ScorecardDto = {
  technicalScore: 1,
  communicationScore: 3,
  fitScore: 5,
  recommendation: 'HOLD',
  note: '  Private review  ',
};
const saved = {
  ...score,
  id: 'evaluation',
  interviewId: room.id,
  interviewerId: interviewer.userId,
  internalNote: 'Private review',
  version: 0,
};
const evidence: InterviewEvidence = {
  applicationId: scope.id,
  transactionId: 'lifecycle-placeholder',
  proposedCount: 0,
  confirmedCount: 0,
  completedCount: 1,
  noShowCount: 0,
  missingEvaluationCount: 0,
};

function fixture() {
  const client = {
    evaluation: {
      findUnique: jest.fn().mockResolvedValue(null),
      findMany: jest.fn().mockResolvedValue([saved]),
      create: jest.fn().mockResolvedValue(saved),
      update: jest.fn().mockResolvedValue({ ...saved, version: 1 }),
    },
    interviewParticipant: {
      findUnique: jest.fn().mockResolvedValue(reviewer),
      update: jest
        .fn()
        .mockResolvedValue({ userId: candidate.userId, attendance: 'ABSENT', version: 3 }),
    },
    interview: { update: jest.fn().mockResolvedValue({ version: 4, accessGeneration: 2 }) },
  };
  const uow = new ManagedUnitOfWork<Prisma.TransactionClient>({
    transaction: (work) => work(client as unknown as Prisma.TransactionClient),
  });
  const repository = {
    interview: jest.fn().mockResolvedValue(room),
    scope: jest.fn().mockResolvedValue(scope),
    lockScope: jest.fn().mockResolvedValue(scope),
    participants: jest.fn().mockResolvedValue([candidate, reviewer]),
    clock: jest.fn().mockResolvedValue(now),
  };
  const policy = { assertRecruiter: jest.fn(), assertInterviewer: jest.fn() };
  const releaseReservations = jest.fn();
  const markInterviewed = jest.fn().mockResolvedValue({ status: 'INTERVIEWED' });
  const publish = jest.fn().mockResolvedValue({ status: 'HIRED' });
  const getEvidence = jest.fn().mockResolvedValue(evidence);
  const cancelOpenForApplication = jest
    .fn()
    .mockResolvedValue({ cancelledInterviewIds: [room.id] });
  const append = jest.fn();
  const write = jest.fn();
  const unexpected = () => {
    throw new Error('Unexpected application port call');
  };
  const service = new EvaluationService(
    uow,
    {
      markInterviewed,
      getSchedulingContext: unexpected,
      onInterviewConfirmed: unexpected,
      onInterviewsCancelled: unexpected,
    },
    { publish },
    { getEvidence, cancelOpenForApplication, getLockScope: unexpected },
    { append },
    { write },
    repository as unknown as EvaluationRepository,
    { releaseReservations } as unknown as PrismaInterviewRepository,
    policy as unknown as EvaluationPolicy,
  );
  return {
    service,
    client,
    repository,
    policy,
    releaseReservations,
    markInterviewed,
    publish,
    getEvidence,
    cancelOpenForApplication,
    append,
    write,
  };
}

describe('EvaluationService', () => {
  it('rejects recruiter writes before resolving an interview or loading its scorecard', async () => {
    const { service, repository } = fixture();
    for (const id of [room.id, 'missing']) {
      await expect(service.saveScorecard(recruiter, id, score)).rejects.toMatchObject({
        status: 403,
      });
    }
    expect(repository.interview).not.toHaveBeenCalled();
    expect(repository.lockScope).not.toHaveBeenCalled();
  });

  it("scopes recruiter context and returns the interviewer's own normalized scorecard", async () => {
    const { service, client, policy } = fixture();
    const context = await service.evaluationContext(recruiter, room.id);
    expect(context).toMatchObject({
      id: room.id,
      serverTime: now.toISOString(),
      participants: [candidate, reviewer],
    });
    expect(policy.assertRecruiter).toHaveBeenCalledWith(
      recruiter,
      scope.companyId,
      expect.anything(),
    );
    await expect(service.ownScorecard(interviewer, room.id)).resolves.toEqual({
      editable: true,
      scorecard: null,
    });
    client.evaluation.findUnique.mockResolvedValue(saved);
    await expect(service.ownScorecard(interviewer, room.id)).resolves.toMatchObject({
      scorecard: { note: 'Private review' },
    });
    expect(client.evaluation.findUnique).toHaveBeenCalledWith({
      where: {
        interviewId_interviewerId: { interviewId: room.id, interviewerId: interviewer.userId },
      },
    });
    expect(policy.assertInterviewer).toHaveBeenCalledWith(
      interviewer,
      scope.companyId,
      room.id,
      expect.anything(),
    );
    await expect(service.listScorecards(recruiter, scope.id)).resolves.toMatchObject([
      { id: saved.id, note: 'Private review' },
    ]);
  });

  it.each([
    [{ ...room, status: 'COMPLETED' }, scope, reviewer],
    [{ ...room, endAt: new Date(now.getTime() + 1) }, scope, reviewer],
    [room, { ...scope, status: 'HIRED' }, reviewer],
    [room, scope, { ...reviewer, attendance: 'UNKNOWN' }],
  ])(
    'prevents editing from an ineligible interview, application or attendance',
    async (meeting, application, participant) => {
      const { service, client, repository, append } = fixture();
      repository.interview.mockResolvedValue(meeting);
      repository.scope.mockResolvedValue(application);
      repository.lockScope.mockResolvedValue(application);
      client.interviewParticipant.findUnique.mockResolvedValue(participant);
      await expect(service.ownScorecard(interviewer, room.id)).resolves.toMatchObject({
        editable: false,
      });
      await expect(service.saveScorecard(interviewer, room.id, score)).rejects.toMatchObject({
        status: 409,
      });
      expect(append).not.toHaveBeenCalled();
    },
  );

  it('records attendance and audits the status without copying the private reason', async () => {
    const { service, client, write } = fixture();
    const input = {
      participantId: candidate.userId,
      attendance: 'ABSENT' as const,
      version: 2,
      reason: '  Private reason  ',
    };
    await expect(service.recordAttendance(recruiter, room.id, input)).resolves.toMatchObject({
      version: 3,
    });
    expect(client.interviewParticipant.update).toHaveBeenCalledWith(
      expect.objectContaining({
        data: expect.objectContaining({
          attendanceReason: 'Private reason',
          attendanceRecordedAt: now,
        }),
      }),
    );
    expect(write).toHaveBeenCalledWith(
      {
        action: 'INTERVIEW_ATTENDANCE_RECORDED',
        actorId: recruiter.userId,
        resourceId: room.id,
        reason: 'ABSENT',
      },
      expect.anything(),
    );
    await service.recordAttendance(recruiter, room.id, { ...input, attendance: 'ATTENDED' });
    expect(client.interviewParticipant.update).toHaveBeenLastCalledWith(
      expect.objectContaining({
        data: expect.objectContaining({ attendanceReason: null }),
      }),
    );
  });

  it('rejects a missing participant or an attempt to undo scored attendance', async () => {
    const { service, client, write } = fixture();
    const input = { attendance: 'UNKNOWN' as const, version: 2 };
    await expect(
      service.recordAttendance(recruiter, room.id, { ...input, participantId: 'unassigned' }),
    ).rejects.toMatchObject({ status: 404 });
    await expect(
      service.recordAttendance(recruiter, room.id, { ...input, participantId: reviewer.userId }),
    ).rejects.toMatchObject({ status: 409 });
    expect(client.interviewParticipant.update).not.toHaveBeenCalled();
    expect(write).not.toHaveBeenCalled();
  });

  it('creates and updates a versioned scorecard without putting the scores or note in the event', async () => {
    const { service, client, append } = fixture();
    await expect(
      service.saveScorecard(interviewer, room.id, { ...score, version: 0 }),
    ).rejects.toMatchObject({ status: 409 });
    await expect(service.saveScorecard(interviewer, room.id, score)).resolves.toMatchObject({
      version: 0,
      note: 'Private review',
    });
    expect(client.evaluation.create).toHaveBeenCalledWith({
      data: expect.objectContaining({
        internalNote: 'Private review',
        interviewerId: interviewer.userId,
        submittedAt: now,
      }),
    });
    client.evaluation.findUnique.mockResolvedValue(saved);
    await expect(service.saveScorecard(interviewer, room.id, score)).rejects.toMatchObject({
      status: 409,
    });
    await expect(
      service.saveScorecard(interviewer, room.id, { ...score, version: 0 }),
    ).resolves.toMatchObject({ version: 1 });
    expect(client.evaluation.update).toHaveBeenCalledWith({
      where: { id: saved.id },
      data: expect.objectContaining({ internalNote: 'Private review', version: { increment: 1 } }),
    });
    expect(append).toHaveBeenCalledTimes(2);
    for (const [event] of append.mock.calls) {
      expect(event.payload).toEqual({
        evaluationId: saved.id,
        interviewId: room.id,
        interviewerId: interviewer.userId,
      });
    }
  });

  it('completes, releases reservations, and marks the application in a single transaction', async () => {
    const { service, releaseReservations, append, markInterviewed } = fixture();
    await expect(service.finish(recruiter, room.id, 3, 'COMPLETED')).resolves.toMatchObject({
      applicationStatus: 'INTERVIEWED',
      status: 'COMPLETED',
    });
    const tx = releaseReservations.mock.calls[0]?.[2];
    expect(releaseReservations).toHaveBeenCalledWith(room.id, 'COMPLETED', tx);
    expect(append).toHaveBeenCalledWith(
      expect.objectContaining({ eventType: 'interview.completed' }),
      tx,
    );
    expect(append).toHaveBeenCalledWith(
      expect.objectContaining({ eventType: 'interview.room_revoke_requested' }),
      tx,
    );
    expect(markInterviewed).toHaveBeenCalledWith(
      expect.objectContaining({
        expectedVersion: scope.version,
        evidence: expect.objectContaining({ transactionId: tx.id }),
      }),
      tx,
    );
  });

  it('records an eligible no-show without advancing an application that has no completed interview', async () => {
    const { service, repository, getEvidence, append, markInterviewed } = fixture();
    repository.participants.mockResolvedValue([{ ...candidate, attendance: 'ABSENT' }, reviewer]);
    getEvidence.mockResolvedValue({ ...evidence, completedCount: 0, noShowCount: 1 });
    await expect(
      service.finish(recruiter, room.id, 3, 'NO_SHOW', 'Private reason'),
    ).resolves.toMatchObject({ applicationStatus: scope.status, status: 'NO_SHOW' });
    expect(markInterviewed).not.toHaveBeenCalled();
    expect(append).toHaveBeenCalledWith(
      expect.objectContaining({
        eventType: 'interview.no_show',
        payload: { interviewId: room.id, applicationId: scope.id, reason: 'NO_SHOW' },
      }),
      expect.anything(),
    );
  });

  it.each([{ missingEvaluationCount: 1 }, { proposedCount: 1 }, { confirmedCount: 1 }])(
    'leaves the application unchanged if evidence is incomplete',
    async (counts) => {
      const { service, getEvidence, markInterviewed } = fixture();
      getEvidence.mockResolvedValue({ ...evidence, ...counts });
      await expect(service.finish(recruiter, room.id, 3, 'COMPLETED')).resolves.toMatchObject({
        applicationStatus: scope.status,
      });
      expect(markInterviewed).not.toHaveBeenCalled();
    },
  );

  it('passes the recruiter version and current evidence to the explicit transition', async () => {
    const { service, markInterviewed } = fixture();
    await service.markInterviewed(recruiter, scope.id, 5);
    expect(markInterviewed).toHaveBeenCalledWith(
      expect.objectContaining({ actor: recruiter, expectedVersion: 5 }),
      expect.anything(),
    );
  });

  it('previews a rejection without mutation and blocks publication while an interview is confirmed', async () => {
    const { service, getEvidence, publish, cancelOpenForApplication } = fixture();
    const input = {
      result: 'REJECTED' as const,
      version: 4,
      publicMessage: '  Public  ',
      internalReason: 'Private',
    };
    getEvidence.mockResolvedValueOnce({ ...evidence, proposedCount: 1 });
    await expect(service.previewResult(recruiter, scope.id, input)).resolves.toEqual({
      result: 'REJECTED',
      publicMessage: 'Public',
    });
    getEvidence.mockResolvedValueOnce({ ...evidence, confirmedCount: 1 });
    await expect(service.publishResult(recruiter, scope.id, input, 'key')).rejects.toMatchObject({
      status: 409,
    });
    expect(publish).not.toHaveBeenCalled();
    expect(cancelOpenForApplication).not.toHaveBeenCalled();
  });

  it('cancels proposals before rejecting, forwards fresh evidence, and keeps the reason out of events', async () => {
    const { service, getEvidence, publish, cancelOpenForApplication, append } = fixture();
    getEvidence
      .mockResolvedValueOnce({ ...evidence, proposedCount: 1 })
      .mockResolvedValueOnce(evidence);
    const input = {
      result: 'REJECTED' as const,
      version: 4,
      publicMessage: '  Public  ',
      internalReason: '  Private  ',
    };
    await service.publishResult(recruiter, scope.id, input, 'same-key');
    const tx = cancelOpenForApplication.mock.calls[0]?.[1];
    expect(cancelOpenForApplication).toHaveBeenCalledWith(
      { applicationId: scope.id, actor: recruiter, reason: 'RESULT_REJECTED' },
      tx,
    );
    expect(publish).toHaveBeenCalledWith(
      expect.objectContaining({
        publicMessage: 'Public',
        internalReason: 'Private',
        idempotencyKey: 'same-key',
        evidence: expect.objectContaining({ proposedCount: 0, transactionId: tx.id }),
      }),
      tx,
    );
    expect(append.mock.calls.map(([item]) => item.eventType)).toEqual([
      'interview.cancelled',
      'interview.room_revoke_requested',
    ]);
    expect(JSON.stringify(append.mock.calls)).not.toContain('Private');
  });

  it('forwards hire publication without cancelling proposals or inventing an internal reason', async () => {
    const { service, repository, publish, cancelOpenForApplication } = fixture();
    repository.scope.mockResolvedValue({ ...scope, status: 'INTERVIEWED' });
    const input = { result: 'HIRED' as const, version: 4, publicMessage: 'Public' };
    await expect(service.previewResult(recruiter, scope.id, input)).resolves.toEqual({
      result: 'HIRED',
      publicMessage: 'Public',
    });
    await service.publishResult(recruiter, scope.id, input, 'key');
    expect(publish).toHaveBeenCalledWith(
      expect.objectContaining({ internalReason: undefined, idempotencyKey: 'key' }),
      expect.anything(),
    );
    expect(cancelOpenForApplication).not.toHaveBeenCalled();
  });
});
