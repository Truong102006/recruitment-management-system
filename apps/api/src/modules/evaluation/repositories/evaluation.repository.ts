import { Inject, Injectable, NotFoundException } from '@nestjs/common';
import { Prisma } from '@prisma/client';
import type { ApplicationStatus } from '../../../../../../libs/contracts/public';
import {
  ManagedUnitOfWork,
  UNIT_OF_WORK,
  type TransactionContext as Tx,
} from '../../../../../../libs/platform/database/unit-of-work';
import { stateConflict } from '../rules/evaluation.rules';

interface ApplicationScope {
  id: string;
  candidateId: string;
  jobId: string;
  companyId: string;
  status: ApplicationStatus;
  version: number;
}

export function evaluationNotFound(): never {
  throw new NotFoundException({ code: 'RESOURCE_NOT_FOUND', message: 'Resource not found' });
}

@Injectable()
export class EvaluationRepository {
  constructor(
    @Inject(UNIT_OF_WORK) private readonly uow: ManagedUnitOfWork<Prisma.TransactionClient>,
  ) {}

  async scope(tx: Tx, applicationId: string): Promise<ApplicationScope> {
    const [row] = await this.uow.clientFor(tx).$queryRaw<ApplicationScope[]>`
      SELECT a.id, a.candidate_id AS "candidateId", a.job_id AS "jobId",
             j.company_id AS "companyId", a.status, a.version
      FROM application a JOIN job_post j ON j.id = a.job_id
      WHERE a.id = ${applicationId}::uuid
    `;
    return row ?? evaluationNotFound();
  }

  async lockScope(tx: Tx, applicationId: string, actorId: string): Promise<ApplicationScope> {
    const initial = await this.scope(tx, applicationId);
    const client = this.uow.clientFor(tx);
    const users = await client.$queryRaw<Array<{ id: string }>>`
      SELECT id FROM user_account
      WHERE id IN (${actorId}::uuid, ${initial.candidateId}::uuid)
        OR id IN (
          SELECT p.user_id FROM interview_participant p JOIN interview i ON i.id = p.interview_id
          WHERE i.application_id = ${applicationId}::uuid
        )
      ORDER BY id FOR UPDATE
    `;
    await client.$queryRaw`SELECT id FROM company WHERE id = ${initial.companyId}::uuid FOR UPDATE`;
    await client.$queryRaw`SELECT id FROM job_post WHERE id = ${initial.jobId}::uuid FOR UPDATE`;
    await client.$queryRaw`SELECT id FROM application WHERE id = ${applicationId}::uuid FOR UPDATE`;
    await client.$queryRaw`
      SELECT id FROM interview WHERE application_id = ${applicationId}::uuid ORDER BY id FOR UPDATE
    `;
    const locked = await this.scope(tx, applicationId);
    if (
      locked.jobId !== initial.jobId ||
      locked.companyId !== initial.companyId ||
      locked.candidateId !== initial.candidateId
    ) {
      stateConflict('Application scope changed. Reload and try again.');
    }
    const participants = await client.$queryRaw<Array<{ id: string }>>`
      SELECT DISTINCT p.user_id AS id
      FROM interview_participant p JOIN interview i ON i.id = p.interview_id
      WHERE i.application_id = ${applicationId}::uuid
    `;
    const lockedUsers = new Set(users.map(({ id }) => id));
    if (participants.some(({ id }) => !lockedUsers.has(id))) {
      stateConflict('Interview participants changed. Reload and try again.');
    }
    return locked;
  }

  async interview(tx: Tx, id: string) {
    const row = await this.uow.clientFor(tx).interview.findUnique({ where: { id } });
    return row ?? evaluationNotFound();
  }

  async participants(tx: Tx, interviewId: string) {
    const client = this.uow.clientFor(tx);
    const [participants, evaluations] = await Promise.all([
      client.interviewParticipant.findMany({ where: { interviewId }, orderBy: { userId: 'asc' } }),
      client.evaluation.findMany({ where: { interviewId }, select: { interviewerId: true } }),
    ]);
    const evaluated = new Set(evaluations.map((row) => row.interviewerId));
    return participants.map((participant) => ({
      ...participant,
      hasScorecard: evaluated.has(participant.userId),
    }));
  }

  async clock(tx: Tx): Promise<Date> {
    const [row] = await this.uow.clientFor(tx).$queryRaw<Array<{ now: Date }>>`
      SELECT clock_timestamp() AS now
    `;
    if (!row) throw new Error('Database clock returned no row');
    return row.now;
  }
}
