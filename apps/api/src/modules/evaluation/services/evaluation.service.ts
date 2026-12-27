import { ForbiddenException, Inject, Injectable } from '@nestjs/common';
import type { Evaluation, Prisma } from '@prisma/client';
import { randomUUID } from 'node:crypto';
import {
  PORTS,
  type Actor,
  type ApplicationPort,
  type ApplicationResultPort,
  type AuditWriterPort,
  type Be3Event,
  type InterviewEvidence,
  type InterviewLifecyclePort,
  type OutboxPort,
} from '../../../../../../libs/contracts/backend';
import {
  ManagedUnitOfWork,
  UNIT_OF_WORK,
  type TransactionContext as Tx,
} from '../../../../../../libs/platform/database/unit-of-work';
import { assertExpectedVersion } from '../../application/rules/application-rule.error';
import {
  decideApplicationTransition,
  isTerminalApplicationStatus,
} from '../../application/rules/application-transition.rules';
import { normalizeRequiredText } from '../../application/rules/text.rules';
import { PrismaInterviewRepository } from '../../interview/repositories/prisma-interview.repository';
import type { AttendanceDto, PublishResultDto, ScorecardDto } from '../dto/evaluation.dto';
import { EvaluationPolicy } from '../policies/evaluation.policy';
import { EvaluationRepository, evaluationNotFound } from '../repositories/evaluation.repository';
import {
  assertCanComplete,
  assertCanMarkNoShow,
  assertInterviewOpen,
  stateConflict,
} from '../rules/evaluation.rules';

function scorecard(row: Evaluation) {
  return {
    id: row.id,
    interviewId: row.interviewId,
    interviewerId: row.interviewerId,
    technicalScore: row.technicalScore,
    communicationScore: row.communicationScore,
    fitScore: row.fitScore,
    recommendation: row.recommendation,
    note: row.internalNote,
    version: row.version,
  };
}

@Injectable()
export class EvaluationService {
  constructor(
    @Inject(UNIT_OF_WORK) private readonly uow: ManagedUnitOfWork<Prisma.TransactionClient>,
    @Inject(PORTS.application) private readonly application: ApplicationPort,
    @Inject(PORTS.applicationResult) private readonly result: ApplicationResultPort,
    @Inject(PORTS.interviewLifecycle) private readonly lifecycle: InterviewLifecyclePort,
    @Inject(PORTS.outbox) private readonly outbox: OutboxPort,
    @Inject(PORTS.audit) private readonly audit: AuditWriterPort,
    private readonly repository: EvaluationRepository,
    private readonly interviews: PrismaInterviewRepository,
    private readonly policy: EvaluationPolicy,
  ) {}

  async ownScorecard(actor: Actor, id: string) {
    return this.uow.run(async (tx) => {
      const interview = await this.repository.interview(tx, id);
      const scope = await this.repository.scope(tx, interview.applicationId);
      await this.policy.assertInterviewer(actor, scope.companyId, id, tx);
      const client = this.uow.clientFor(tx);
      const row = await client.evaluation.findUnique({
        where: { interviewId_interviewerId: { interviewId: id, interviewerId: actor.userId } },
      });
      const participant = await client.interviewParticipant.findUnique({
        where: { interviewId_userId: { interviewId: id, userId: actor.userId } },
      });
      const now = await this.repository.clock(tx);
      return {
        scorecard: row ? scorecard(row) : null,
        editable:
          interview.status === 'CONFIRMED' &&
          now >= interview.endAt &&
          !isTerminalApplicationStatus(scope.status) &&
          participant?.attendance === 'ATTENDED',
      };
    });
  }

  async evaluationContext(actor: Actor, id: string) {
    return this.uow.run(async (tx) => {
      const interview = await this.repository.interview(tx, id);
      const scope = await this.repository.scope(tx, interview.applicationId);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      const participants = await this.repository.participants(tx, id);
      const now = await this.repository.clock(tx);
      return {
        id,
        applicationId: scope.id,
        version: interview.version,
        status: interview.status,
        endAt: interview.endAt.toISOString(),
        serverTime: now.toISOString(),
        participants: participants.map(
          ({ userId, participantRole, attendance, attendanceReason, hasScorecard, version }) => ({
            userId,
            participantRole,
            attendance,
            attendanceReason,
            hasScorecard,
            version,
          }),
        ),
      };
    });
  }

  async listScorecards(actor: Actor, applicationId: string) {
    return this.uow.run(async (tx) => {
      const scope = await this.repository.scope(tx, applicationId);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      const rows = await this.uow.clientFor(tx).evaluation.findMany({
        where: { interview: { applicationId } },
        orderBy: [{ submittedAt: 'asc' }, { id: 'asc' }],
      });
      return rows.map(scorecard);
    });
  }

  async recordAttendance(actor: Actor, id: string, input: AttendanceDto) {
    return this.uow.run(async (tx) => {
      const scope = await this.lockInterview(tx, actor, id);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      const interview = await this.repository.interview(tx, id);
      const now = await this.repository.clock(tx);
      assertInterviewOpen(interview, scope.status, now);
      const participants = await this.repository.participants(tx, id);
      const participant = participants.find((row) => row.userId === input.participantId);
      if (!participant) return evaluationNotFound();
      assertExpectedVersion(input.version, participant.version);
      if (participant.hasScorecard && input.attendance !== 'ATTENDED') {
        stateConflict('Attendance cannot be removed after a scorecard has been submitted');
      }
      const reason =
        input.attendance === 'ABSENT' ? normalizeRequiredText(input.reason, 1000) : null;
      const updated = await this.uow.clientFor(tx).interviewParticipant.update({
        where: { interviewId_userId: { interviewId: id, userId: participant.userId } },
        data: {
          attendance: input.attendance,
          attendanceReason: reason,
          attendanceRecordedBy: actor.userId,
          attendanceRecordedAt: now,
          version: { increment: 1 },
        },
        select: { userId: true, attendance: true, version: true },
      });
      await this.audit.write(
        {
          action: 'INTERVIEW_ATTENDANCE_RECORDED',
          actorId: actor.userId,
          resourceId: id,
          reason: input.attendance,
        },
        tx,
      );
      return updated;
    });
  }

  async saveScorecard(actor: Actor, id: string, input: ScorecardDto) {
    // Reject by role before looking up the interview, even for an unknown ID.
    if (!actor.roles.includes('INTERVIEWER')) {
      throw new ForbiddenException({
        code: 'ACTION_FORBIDDEN',
        message: 'Only interviewers can submit a scorecard',
      });
    }
    return this.uow.run(async (tx) => {
      const scope = await this.lockInterview(tx, actor, id);
      await this.policy.assertInterviewer(actor, scope.companyId, id, tx);
      const interview = await this.repository.interview(tx, id);
      const now = await this.repository.clock(tx);
      assertInterviewOpen(interview, scope.status, now);
      const client = this.uow.clientFor(tx);
      const participant = await client.interviewParticipant.findUnique({
        where: { interviewId_userId: { interviewId: id, userId: actor.userId } },
      });
      if (participant?.attendance !== 'ATTENDED')
        stateConflict('Only an interviewer who attended can submit a scorecard');
      const identity = { interviewId: id, interviewerId: actor.userId };
      const existing = await client.evaluation.findUnique({
        where: { interviewId_interviewerId: identity },
      });
      const data = {
        technicalScore: input.technicalScore,
        communicationScore: input.communicationScore,
        fitScore: input.fitScore,
        recommendation: input.recommendation,
        internalNote: normalizeRequiredText(input.note, 5000),
      };
      if (existing) {
        if (input.version === undefined)
          stateConflict('A version is required to update the scorecard');
        assertExpectedVersion(input.version, existing.version);
      } else if (input.version !== undefined) {
        stateConflict('A new scorecard must not have a version');
      }
      const saved = existing
        ? await client.evaluation.update({
            where: { id: existing.id },
            data: { ...data, updatedAt: now, version: { increment: 1 } },
          })
        : await client.evaluation.create({
            data: { ...identity, ...data, submittedAt: now, updatedAt: now },
          });
      await this.outbox.append(
        {
          eventId: randomUUID(),
          eventType: 'evaluation.submitted',
          schemaVersion: 1,
          aggregateType: 'EVALUATION',
          aggregateId: saved.id,
          aggregateVersion: saved.version,
          occurredAt: now.toISOString(),
          payload: { evaluationId: saved.id, interviewId: id, interviewerId: actor.userId },
        },
        tx,
      );
      return scorecard(saved);
    });
  }

  async finish(
    actor: Actor,
    id: string,
    version: number,
    outcome: 'COMPLETED' | 'NO_SHOW',
    rawReason?: string,
  ) {
    return this.uow.run(async (tx) => {
      const scope = await this.lockInterview(tx, actor, id);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      const interview = await this.repository.interview(tx, id);
      const now = await this.repository.clock(tx);
      assertInterviewOpen(interview, scope.status, now);
      assertExpectedVersion(version, interview.version);
      const participants = await this.repository.participants(tx, id);
      const reason = outcome === 'NO_SHOW' ? normalizeRequiredText(rawReason, 1000) : null;
      if (outcome === 'COMPLETED') assertCanComplete(participants);
      else assertCanMarkNoShow(participants, interview.endAt, now);

      const updated = await this.uow.clientFor(tx).interview.update({
        where: { id },
        data: {
          status: outcome,
          outcomeReason: reason,
          completedAt: now,
          version: { increment: 1 },
          accessGeneration: { increment: 1 },
          roomAccessState: 'REVOKE_PENDING',
        },
      });
      await this.interviews.releaseReservations(id, outcome, tx);
      const event = this.interviewEvent(id, updated.version, now);
      const payload = { interviewId: id, applicationId: scope.id };
      await this.outbox.append(
        outcome === 'COMPLETED'
          ? { ...event, eventType: 'interview.completed', payload }
          : { ...event, eventType: 'interview.no_show', payload: { ...payload, reason: outcome } },
        tx,
      );
      await this.outbox.append(
        {
          ...this.interviewEvent(id, updated.version, now),
          eventType: 'interview.room_revoke_requested',
          payload: { interviewId: id, accessGeneration: updated.accessGeneration, reason: outcome },
        },
        tx,
      );
      await this.audit.write(
        {
          action: outcome === 'COMPLETED' ? 'INTERVIEW_COMPLETED' : 'INTERVIEW_NO_SHOW',
          actorId: actor.userId,
          resourceId: id,
          reason: reason ?? outcome,
        },
        tx,
      );
      const evidence = await this.evidence(scope.id, tx);
      const transition =
        evidence.completedCount > 0 &&
        evidence.missingEvaluationCount === 0 &&
        evidence.proposedCount === 0 &&
        evidence.confirmedCount === 0 &&
        scope.status === 'INTERVIEW_SCHEDULED'
          ? await this.application.markInterviewed(
              { actor, applicationId: scope.id, expectedVersion: scope.version, evidence },
              tx,
            )
          : null;
      return {
        id,
        status: outcome,
        version: updated.version,
        applicationStatus: transition?.status ?? scope.status,
      };
    });
  }

  async markInterviewed(actor: Actor, applicationId: string, version: number) {
    return this.uow.run(async (tx) => {
      const scope = await this.repository.lockScope(tx, applicationId, actor.userId);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      return this.application.markInterviewed(
        {
          actor,
          applicationId,
          expectedVersion: version,
          evidence: await this.evidence(applicationId, tx),
        },
        tx,
      );
    });
  }

  async previewResult(actor: Actor, applicationId: string, input: PublishResultDto) {
    return this.uow.run(async (tx) => {
      const scope = await this.repository.scope(tx, applicationId);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      const evidence = await this.evidence(applicationId, tx);
      this.assertResultSchedule(input.result, evidence);
      const decision = decideApplicationTransition(
        { applicationId, status: scope.status, version: scope.version },
        {
          kind: 'PUBLISH_RESULT',
          expectedVersion: input.version,
          result: input.result,
          publicMessage: input.publicMessage,
          internalReason: input.internalReason,
          evidence: input.result === 'REJECTED' ? { ...evidence, proposedCount: 0 } : evidence,
          transactionId: tx.id,
        },
      );
      return { result: decision.toStatus, publicMessage: decision.publication?.publicMessage };
    });
  }

  async publishResult(
    actor: Actor,
    applicationId: string,
    input: PublishResultDto,
    idempotencyKey: string,
  ) {
    return this.uow.run(async (tx) => {
      const scope = await this.repository.lockScope(tx, applicationId, actor.userId);
      await this.policy.assertRecruiter(actor, scope.companyId, tx);
      let evidence = await this.evidence(applicationId, tx);
      this.assertResultSchedule(input.result, evidence);
      if (
        input.result === 'REJECTED' &&
        evidence.proposedCount > 0 &&
        !isTerminalApplicationStatus(scope.status)
      ) {
        const cancelled = await this.lifecycle.cancelOpenForApplication(
          { applicationId, actor, reason: 'RESULT_REJECTED' },
          tx,
        );
        const now = await this.repository.clock(tx);
        for (const interviewId of cancelled.cancelledInterviewIds) {
          const interview = await this.repository.interview(tx, interviewId);
          await this.outbox.append(
            {
              ...this.interviewEvent(interviewId, interview.version, now),
              eventType: 'interview.cancelled',
              payload: {
                interviewId,
                applicationId,
                reason: 'RESULT_REJECTED',
                cancelledBy: actor.userId,
              },
            },
            tx,
          );
          await this.outbox.append(
            {
              ...this.interviewEvent(interviewId, interview.version, now),
              eventType: 'interview.room_revoke_requested',
              payload: {
                interviewId,
                accessGeneration: interview.accessGeneration,
                reason: 'RESULT_REJECTED',
              },
            },
            tx,
          );
        }
        evidence = await this.evidence(applicationId, tx);
      }
      return this.result.publish(
        {
          actor,
          applicationId,
          expectedVersion: input.version,
          result: input.result,
          publicMessage: normalizeRequiredText(input.publicMessage, 3000),
          internalReason:
            input.result === 'REJECTED' || input.internalReason !== undefined
              ? normalizeRequiredText(input.internalReason)
              : undefined,
          idempotencyKey,
          evidence,
        },
        tx,
      );
    });
  }

  private async lockInterview(tx: Tx, actor: Actor, id: string) {
    const interview = await this.repository.interview(tx, id);
    return this.repository.lockScope(tx, interview.applicationId, actor.userId);
  }

  private async evidence(applicationId: string, tx: Tx): Promise<InterviewEvidence> {
    const evidence = await this.lifecycle.getEvidence(applicationId, tx);
    return { ...evidence, transactionId: tx.id };
  }

  private assertResultSchedule(
    result: PublishResultDto['result'],
    evidence: InterviewEvidence,
  ): void {
    if (result === 'REJECTED' && evidence.confirmedCount > 0) {
      stateConflict('Resolve confirmed interviews before rejecting the application');
    }
  }

  private interviewEvent(
    id: string,
    version: number,
    now: Date,
  ): Omit<Be3Event, 'eventType' | 'payload'> {
    return {
      eventId: randomUUID(),
      schemaVersion: 1,
      aggregateType: 'INTERVIEW',
      aggregateId: id,
      aggregateVersion: version,
      occurredAt: now.toISOString(),
    };
  }
}
