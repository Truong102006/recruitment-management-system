import { Inject, Injectable } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import { randomUUID } from 'node:crypto';
import {
  PORTS,
  type Actor,
  type ApplicationContext,
  type ApplicationPort,
  type AuditWriterPort,
  type OutboxPort,
} from '../../../../../../libs/contracts/backend';
import type {
  Be3Event,
  Be3EventPayloads,
} from '../../../../../../libs/contracts/backend/be3-events';
import type {
  InterviewDetailDto,
  InterviewParticipantDto,
} from '../../../../../../libs/contracts/public';
import {
  UNIT_OF_WORK,
  type TransactionContext,
  type UnitOfWork,
} from '../../../../../../libs/platform/database/unit-of-work';
import type { LockTarget } from '../../../../../../libs/platform/database/lock-plan';
import { hashRequest } from '../../../../../../libs/platform/idempotency/request-hash';
import {
  IdempotencyError,
  SqlIdempotencyStore,
} from '../../../../../../libs/platform/idempotency/sql-idempotency-store';
import {
  ConflictError,
  ForbiddenError,
  NotFoundError,
  ServiceUnavailableError,
  ValidationError,
} from '../../../../../../libs/platform/errors/domain.error';
import { VIDEO_PORT, type VideoPort } from '../../../../../../libs/platform/video/video.port';
import type {
  CancelInterviewDto,
  InterviewListQuery,
  RescheduleInterviewDto,
  RespondInterviewDto,
  ScheduleInterviewDto,
} from '../dto/interview.dto';
import { PrismaNotificationRepository } from '../../notification/repositories/prisma-notification.repository';
import { InterviewPolicy } from '../policies/interview.policy';
import {
  PrismaInterviewRepository,
  type InterviewApplicationScope,
  type InterviewRow,
} from '../repositories/prisma-interview.repository';
import { JoinAccessRules } from '../rules/join-access.rules';
import { ScheduleRules } from '../rules/schedule.rules';

const stateConflict = (message: string) => new ConflictError(message, 'STATE_CONFLICT');
const notFound = () =>
  new NotFoundError('Interview or application not found', 'RESOURCE_NOT_FOUND');
const forbidden = () => new ForbiddenError('Interview access denied', 'ACTION_FORBIDDEN');
const badRequest = (message: string) => new ValidationError(message);

@Injectable()
export class InterviewService {
  constructor(
    @Inject(UNIT_OF_WORK) private readonly uow: UnitOfWork,
    @Inject(PrismaInterviewRepository) private readonly repo: PrismaInterviewRepository,
    @Inject(InterviewPolicy) private readonly policy: InterviewPolicy,
    @Inject(PORTS.application) private readonly applications: ApplicationPort,
    @Inject(PORTS.outbox) private readonly outbox: OutboxPort,
    @Inject(PORTS.audit) private readonly audit: AuditWriterPort,
    @Inject(SqlIdempotencyStore) private readonly idempotency: SqlIdempotencyStore,
    @Inject(VIDEO_PORT) private readonly video: VideoPort,
    @Inject(PrismaNotificationRepository)
    private readonly notifications: PrismaNotificationRepository,
  ) {}

  async list(actor: Actor, query: InterviewListQuery, applicationId?: string) {
    return this.uow.run(async (tx) => {
      if (applicationId) {
        const scope = await this.scope(applicationId, tx);
        const access = await this.repo.access(scope.companyId, actor.userId, tx);
        if (scope.candidateId !== actor.userId && !access?.recruiter) {
          const visible = await this.repo.findVisibleIds(actor.userId, { applicationId }, tx);
          if (!actor.roles.includes('INTERVIEWER') || visible.length === 0) throw notFound();
        }
      }
      const from = query.from ? new Date(query.from) : undefined;
      const to = query.to ? new Date(query.to) : undefined;
      if (from && to && from >= to) throw badRequest('from must be before to');
      const ids = await this.repo.findVisibleIds(
        actor.userId,
        { ...query, from, to, applicationId },
        tx,
      );
      const result = [];
      for (const item of ids) {
        const recruiter = item.recruiter && actor.roles.includes('RECRUITER');
        if (recruiter || item.participant) {
          result.push(
            this.view(await this.readDetail(item.id, tx), actor, recruiter, item.operational),
          );
        }
      }
      return result;
    });
  }

  detail(actor: Actor, id: string) {
    return this.uow.run(async (tx) => {
      const data = await this.readDetail(id, tx);
      const scope = await this.scope(data.applicationId, tx);
      const access = await this.repo.access(scope.companyId, actor.userId, tx);
      const recruiter = Boolean(access?.recruiter);
      const assigned = data.participants.find((p) => p.userId === actor.userId);
      const participant = Boolean(
        assigned &&
        (assigned.participantRole === 'CANDIDATE' ? access?.candidate : access?.interviewer),
      );
      if (!recruiter && !participant) throw notFound();
      this.policy.assertCanRead(actor, recruiter, participant);
      return this.view(data, actor, recruiter, Boolean(access?.operational));
    });
  }

  propose(actor: Actor, applicationId: string, dto: ScheduleInterviewDto, key?: string) {
    if (!key || key.length > 100 || key.trim() !== key)
      throw badRequest('Idempotency-Key must contain 1–100 characters');
    const schedule = this.schedule(dto);
    return this.mutate(async (tx) => {
      const scope = await this.scope(applicationId, tx);
      await this.lock(scope, [actor.userId, scope.candidateId, ...schedule.interviewerIds], [], tx);
      const application = await this.applications.getSchedulingContext(applicationId, actor, tx);
      const operation = 'interview.propose';
      const request = {
        userId: actor.userId,
        operation,
        key,
        requestHash: hashRequest(operation, applicationId, {
          startAt: schedule.startAt.toISOString(),
          endAt: schedule.endAt.toISOString(),
          interviewerIds: schedule.interviewerIds,
        }),
      };
      const claim = await this.idempotency.claim(request, tx);
      if (claim.kind === 'conflict') throw new IdempotencyError('KEY_CONFLICT');
      if (claim.kind === 'in_progress') throw new IdempotencyError('REQUEST_IN_PROGRESS');
      if (claim.kind === 'replay')
        return this.view(await this.readDetail(claim.resourceId, tx), actor, true, true);
      this.policy.assertCanPropose(actor, true);
      const result = await this.createProposal(actor, application, schedule, tx);
      await this.idempotency.complete(request, { resourceId: result.id, responseCode: 201 }, tx);
      return result;
    });
  }

  reschedule(actor: Actor, id: string, dto: RescheduleInterviewDto) {
    const schedule = this.schedule(dto);
    return this.mutate(async (tx) => {
      const initial = await this.interview(id, tx);
      const scope = await this.scope(initial.applicationId, tx);
      await this.lock(
        scope,
        [actor.userId, scope.candidateId, ...schedule.interviewerIds],
        [id],
        tx,
      );
      const application = await this.applications.getSchedulingContext(
        scope.applicationId,
        actor,
        tx,
      );
      const old = await this.interview(id, tx);
      this.checkVersion(old, dto.interviewVersion);
      if (old.status !== 'CONFIRMED' || old.startAt <= (await this.repo.now(tx))) {
        throw stateConflict('Only a confirmed interview that has not started can be rescheduled');
      }
      const pendingId = await this.repo.pendingReplacement(id, tx);
      if (pendingId) {
        const pending = await this.interview(pendingId, tx);
        if (pending.expiresAt > (await this.repo.now(tx)))
          throw stateConflict('An active replacement proposal already exists');
        const expired = await this.repo.expireProposal(pending.id, pending.version, tx);
        if (expired) {
          await this.event(
            'interview.expired',
            pending.id,
            pending.version + 1,
            await this.repo.now(tx),
            {
              interviewId: pending.id,
              applicationId: pending.applicationId,
            },
            tx,
          );
        }
      }
      return this.createProposal(actor, application, schedule, tx, old);
    });
  }

  respond(actor: Actor, id: string, dto: RespondInterviewDto) {
    return this.mutate(async (tx) => {
      const initial = await this.interview(id, tx);
      const scope = await this.scope(initial.applicationId, tx);
      const participants = await this.repo.findParticipants(id, tx);
      const oldId = initial.replacesInterviewId;
      const oldParticipants = oldId ? await this.repo.findParticipants(oldId, tx) : [];
      await this.lock(
        scope,
        [
          actor.userId,
          initial.createdBy,
          ...participants.map((p) => p.userId),
          ...oldParticipants.map((p) => p.userId),
        ],
        oldId ? [id, oldId] : [id],
        tx,
      );
      const interview = await this.interview(id, tx);
      const participant = await this.checkParticipant(actor, interview, scope, tx);
      this.policy.assertCanRespond(actor, participant.userId);
      this.checkVersion(interview, dto.interviewVersion);
      const now = await this.repo.now(tx);
      if (interview.status !== 'PROPOSED' || interview.expiresAt <= now) {
        throw stateConflict('The proposal is no longer open');
      }
      const current = await this.repo.findParticipants(id, tx);
      if (current.find((p) => p.userId === actor.userId)?.response !== 'PENDING') {
        throw stateConflict('The invitation already has a response');
      }
      const finalAcceptance =
        dto.response === 'ACCEPTED' &&
        current.every((p) => p.userId === actor.userId || p.response === 'ACCEPTED');
      if (!(await this.repo.updateParticipantResponse(id, actor.userId, dto.response, tx)))
        throw notFound();
      if (
        !finalAcceptance &&
        !(await this.repo.recordResponse(id, dto.response, interview.version, tx))
      ) {
        throw stateConflict('The proposal changed');
      }
      const version = interview.version + 1;
      const responseEvent = await this.event(
        'interview.responded',
        id,
        version,
        now,
        { interviewId: id, userId: actor.userId, response: dto.response },
        tx,
      );
      await this.audit.write(
        {
          action: 'interview.responded',
          actorId: actor.userId,
          resourceId: id,
          reason: dto.response,
        },
        tx,
      );
      if (dto.response === 'DECLINED') {
        // The shared worker does not deliver interview.responded. Use the notification module's exported writer.
        await this.notifications.createNotification(
          {
            userId: interview.createdBy,
            eventId: responseEvent,
            title: 'Đề xuất phỏng vấn bị từ chối',
            content: 'Một người tham gia đã từ chối đề xuất lịch phỏng vấn.',
            targetType: 'INTERVIEW',
            targetId: id,
          },
          tx,
        );
      }
      if (finalAcceptance) await this.confirm(actor, interview, scope, current, now, tx);
      return this.view(await this.readDetail(id, tx), actor, false, true);
    });
  }

  cancel(actor: Actor, id: string, dto: CancelInterviewDto) {
    return this.mutate(async (tx) => {
      const initial = await this.interview(id, tx);
      const scope = await this.scope(initial.applicationId, tx);
      const participants = await this.repo.findParticipants(id, tx);
      await this.lock(scope, [actor.userId, ...participants.map((p) => p.userId)], [id], tx);
      const application = await this.applications.getSchedulingContext(
        scope.applicationId,
        actor,
        tx,
      );
      this.policy.assertCanCancel(actor, true);
      const interview = await this.interview(id, tx);
      this.checkVersion(interview, dto.interviewVersion);
      if (
        interview.startAt <= (await this.repo.now(tx)) ||
        !['PROPOSED', 'CONFIRMED'].includes(interview.status)
      ) {
        throw stateConflict('Only an open interview that has not started can be cancelled');
      }
      const reason = dto.reason.trim().normalize('NFC');
      const pending = await this.repo.pendingReplacement(id, tx);
      if (pending) {
        await this.repo.lock([{ table: 'interview', id: pending }], tx);
        const replacement = await this.interview(pending, tx);
        if (replacement.status === 'PROPOSED')
          await this.cancelRow(replacement, actor, 'ORIGINAL_CANCELLED', tx);
      }
      await this.cancelRow(interview, actor, reason, tx);
      if (interview.status === 'CONFIRMED' && application.status === 'INTERVIEW_SCHEDULED') {
        await this.applications.onInterviewsCancelled(
          {
            actor,
            applicationId: application.applicationId,
            expectedVersion: application.version,
            interviewIds: [id],
            evidence: await this.repo.getEvidence(application.applicationId, tx),
          },
          tx,
        );
      }
      return this.view(await this.readDetail(id, tx), actor, true, true);
    });
  }

  async join(actor: Actor, id: string) {
    return this.uow.run(async (tx) => {
      const initial = await this.interview(id, tx);
      const scope = await this.scope(initial.applicationId, tx);
      await this.lock(scope, [actor.userId], [id], tx);
      const interview = await this.interview(id, tx);
      const participant = await this.checkParticipant(actor, interview, scope, tx);
      this.policy.assertCanJoin(actor, participant.userId === actor.userId);
      const now = await this.repo.now(tx);
      const { ttlSeconds } = JoinAccessRules.assertCanJoin({ ...interview, now });
      if (interview.roomAccessState !== 'ACTIVE') throw forbidden();
      if (
        process.env.NODE_ENV === 'production' &&
        (!process.env.JITSI_DOMAIN || !process.env.JITSI_APP_ID || !process.env.JITSI_APP_SECRET)
      ) {
        throw new ServiceUnavailableError('Video room is unavailable', 'VIDEO_UNAVAILABLE');
      }
      const expiresAt = new Date(now.getTime() + ttlSeconds * 1000).toISOString();
      try {
        const { domain, roomName, token } = await this.video.issueJoinGrant({
          operationId: randomUUID(),
          interviewId: id,
          userId: actor.userId,
          accessGeneration: interview.accessGeneration,
          expiresAt,
          roomKey: interview.roomKey,
        });
        return { roomConfig: { domain, roomName }, token, ttlSeconds, expiresAt };
      } catch {
        throw new ServiceUnavailableError('Video room is unavailable', 'VIDEO_UNAVAILABLE');
      }
    });
  }

  private async confirm(
    responder: Actor,
    interview: InterviewRow,
    scope: InterviewApplicationScope,
    participants: InterviewParticipantDto[],
    now: Date,
    tx: TransactionContext,
  ) {
    // The recorded organizer supplies BE2's recruiter authority. Interview audit retains the actual responder.
    const organizer: Actor = { userId: interview.createdBy, roles: ['RECRUITER'], sessionId: '' };
    if (!(await this.repo.access(scope.companyId, organizer.userId, tx))?.recruiter)
      throw forbidden();
    const application = await this.applications.getSchedulingContext(
      scope.applicationId,
      organizer,
      tx,
    );
    const interviewerIds = participants
      .filter((p) => p.participantRole === 'INTERVIEWER')
      .map((p) => p.userId);
    const schedule = { startAt: interview.startAt, endAt: interview.endAt, interviewerIds };
    await this.checkSchedule(application, schedule, now, tx);
    let old: InterviewRow | undefined;
    if (interview.replacesInterviewId) {
      old = await this.interview(interview.replacesInterviewId, tx);
      if (
        old.status !== 'CONFIRMED' ||
        old.startAt <= now ||
        old.applicationId !== interview.applicationId
      ) {
        throw stateConflict('The original interview can no longer be replaced');
      }
      await this.cancelRow(old, responder, 'RESCHEDULED', tx);
    }

    await this.repo.createReservations(
      participants.map((p) => ({
        interviewId: interview.id,
        userId: p.userId,
        startAt: schedule.startAt,
        endAt: schedule.endAt,
      })),
      tx,
    );
    const result = await this.repo.confirmInterview(interview.id, interview.version, tx);
    if (!result.success) throw stateConflict('The proposal changed');
    await this.applications.onInterviewConfirmed(
      {
        actor: organizer,
        applicationId: application.applicationId,
        interviewId: interview.id,
        expectedVersion: application.version,
      },
      tx,
    );
    await this.event(
      'interview.confirmed',
      interview.id,
      result.newVersion,
      now,
      {
        interviewId: interview.id,
        applicationId: application.applicationId,
        startAt: schedule.startAt.toISOString(),
        endAt: schedule.endAt.toISOString(),
      },
      tx,
    );
    if (old) {
      await this.event(
        'interview.rescheduled',
        interview.id,
        result.newVersion,
        now,
        {
          interviewId: interview.id,
          oldInterviewId: old.id,
          applicationId: application.applicationId,
        },
        tx,
      );
    }
    await this.audit.write(
      {
        action: 'interview.confirmed',
        actorId: responder.userId,
        resourceId: interview.id,
        reason: 'ALL_ACCEPTED',
      },
      tx,
    );
  }

  private async checkParticipant(
    actor: Actor,
    interview: InterviewRow,
    scope: InterviewApplicationScope,
    tx: TransactionContext,
  ) {
    const participant = (await this.repo.findParticipants(interview.id, tx)).find(
      (p) => p.userId === actor.userId,
    );
    if (!participant) throw forbidden();
    const access = await this.repo.access(scope.companyId, actor.userId, tx);
    const eligible =
      participant?.participantRole === 'CANDIDATE'
        ? scope.candidateId === actor.userId && access?.candidate
        : access?.interviewer;
    if (!access?.operational || !eligible) throw forbidden();
    return participant;
  }

  private schedule(dto: ScheduleInterviewDto) {
    return {
      startAt: new Date(dto.startAt),
      endAt: new Date(dto.endAt),
      interviewerIds: dto.interviewerIds.map((id) => id.toLowerCase()).sort(),
    };
  }

  private async checkSchedule(
    application: ApplicationContext,
    schedule: ReturnType<InterviewService['schedule']>,
    now: Date,
    tx: TransactionContext,
  ) {
    ScheduleRules.validateSchedule({ ...schedule, candidateId: application.candidateId, now });
    if (!(await this.repo.access(application.companyId, application.candidateId, tx))?.candidate) {
      throw stateConflict('The candidate is no longer available for scheduling');
    }
    for (const id of schedule.interviewerIds) {
      if (!(await this.repo.access(application.companyId, id, tx))?.interviewer) {
        throw badRequest('Every interviewer must be active and assigned to the company');
      }
    }
  }

  private async createProposal(
    actor: Actor,
    application: ApplicationContext,
    schedule: ReturnType<InterviewService['schedule']>,
    tx: TransactionContext,
    old?: InterviewRow,
  ) {
    const now = await this.repo.now(tx);
    await this.checkSchedule(application, schedule, now, tx);
    const id = await this.repo.createProposed(
      {
        ...schedule,
        applicationId: application.applicationId,
        createdBy: actor.userId,
        candidateId: application.candidateId,
        replacesInterviewId: old?.id,
        expiresAt: old && old.startAt < schedule.startAt ? old.startAt : schedule.startAt,
      },
      tx,
    );
    await this.event(
      'interview.proposed',
      id,
      0,
      now,
      {
        interviewId: id,
        applicationId: application.applicationId,
        candidateId: application.candidateId,
        interviewerIds: schedule.interviewerIds,
        startAt: schedule.startAt.toISOString(),
        endAt: schedule.endAt.toISOString(),
      },
      tx,
    );
    await this.audit.write(
      {
        action: 'interview.proposed',
        actorId: actor.userId,
        resourceId: id,
        reason: old ? 'REPLACEMENT' : 'PROPOSED',
      },
      tx,
    );
    return this.view(await this.readDetail(id, tx), actor, true, true);
  }

  private async cancelRow(
    interview: InterviewRow,
    actor: Actor,
    reason: string,
    tx: TransactionContext,
  ) {
    const { success, newVersion } = await this.repo.cancelInterview(
      interview.id,
      reason,
      actor.userId,
      interview.version,
      tx,
    );
    if (!success) throw stateConflict('The interview changed');
    const now = await this.repo.now(tx);
    await this.repo.releaseReservations(interview.id, reason.slice(0, 100), tx);
    await this.event(
      'interview.cancelled',
      interview.id,
      newVersion,
      now,
      {
        interviewId: interview.id,
        applicationId: interview.applicationId,
        reason,
        cancelledBy: actor.userId,
      },
      tx,
    );
    if (interview.status === 'CONFIRMED') {
      await this.event(
        'interview.room_revoke_requested',
        interview.id,
        newVersion,
        now,
        {
          interviewId: interview.id,
          accessGeneration: interview.accessGeneration,
          reason,
        },
        tx,
      );
    }
    await this.audit.write(
      { action: 'interview.cancelled', actorId: actor.userId, resourceId: interview.id, reason },
      tx,
    );
  }

  private async mutate<T>(work: (tx: TransactionContext) => Promise<T>): Promise<T> {
    try {
      return await this.uow.run(work);
    } catch (error) {
      if (error instanceof Prisma.PrismaClientKnownRequestError && error.code === 'P2010') {
        if (error.meta?.code === '23P01') {
          throw new ConflictError(
            'A participant already has a confirmed interview during this time',
            'TIME_CONFLICT',
          );
        }
        if (error.meta?.code === '23505')
          throw stateConflict('An interview operation already exists for this request');
      }
      throw error;
    }
  }

  private lock(
    scope: InterviewApplicationScope,
    users: string[],
    interviews: string[],
    tx: TransactionContext,
  ) {
    const targets: LockTarget[] = [
      ...users.map((id): LockTarget => ({ table: 'user_account', id })),
      { table: 'company', id: scope.companyId },
      { table: 'job_post', id: scope.jobId },
      { table: 'application', id: scope.applicationId },
      ...interviews.map((id): LockTarget => ({ table: 'interview', id })),
    ];
    return this.repo.lock(targets, tx);
  }

  private async scope(id: string, tx: TransactionContext) {
    const scope = await this.repo.applicationScope(id, tx);
    if (!scope) throw notFound();
    return scope;
  }

  private async interview(id: string, tx: TransactionContext) {
    const row = await this.repo.findById(id, tx);
    if (!row) throw notFound();
    return row;
  }

  private async readDetail(id: string, tx: TransactionContext) {
    const row = await this.repo.findDetail(id, tx);
    if (!row) throw notFound();
    return row;
  }

  private checkVersion(interview: InterviewRow, version: number) {
    if (interview.version !== version) {
      throw new ConflictError(
        'The interview was updated. Reload and try again.',
        'VERSION_CONFLICT',
      );
    }
  }

  private view(
    row: InterviewDetailDto & { jobTitle: string },
    actor: Actor,
    recruiter: boolean,
    operational: boolean,
  ) {
    const own = row.participants.find((participant) => participant.userId === actor.userId);
    const participants = row.participants.map(({ email, attendanceReason, ...participant }) =>
      recruiter || participant.userId === actor.userId
        ? { ...participant, email, attendanceReason }
        : participant,
    );
    return {
      ...row,
      participants,
      outcomeReason: recruiter ? row.outcomeReason : null,
      canManage: recruiter && operational,
      canRespond: Boolean(own?.response === 'PENDING' && operational),
      canJoin: Boolean(own && operational && row.roomAccessState === 'ACTIVE'),
    };
  }

  private async event<K extends keyof Be3EventPayloads>(
    eventType: K,
    id: string,
    version: number,
    now: Date,
    payload: Be3EventPayloads[K],
    tx: TransactionContext,
  ) {
    const eventId = randomUUID();
    await this.outbox.append(
      {
        eventType,
        eventId,
        schemaVersion: 1,
        aggregateType: 'INTERVIEW',
        aggregateId: id,
        aggregateVersion: version,
        occurredAt: now.toISOString(),
        payload,
      } as Be3Event,
      tx,
    );
    return eventId;
  }
}
