import { ForbiddenException, Inject, Injectable } from '@nestjs/common';
import type { Prisma } from '@prisma/client';
import {
  PORTS,
  type Actor,
  type CompanyAccessPort,
} from '../../../../../../libs/contracts/backend';
import {
  ManagedUnitOfWork,
  UNIT_OF_WORK,
  type TransactionContext as Tx,
} from '../../../../../../libs/platform/database/unit-of-work';
import { evaluationNotFound } from '../repositories/evaluation.repository';

@Injectable()
export class EvaluationPolicy {
  constructor(
    @Inject(UNIT_OF_WORK) private readonly uow: ManagedUnitOfWork<Prisma.TransactionClient>,
    @Inject(PORTS.companyAccess) private readonly company: CompanyAccessPort,
  ) {}

  async assertRecruiter(actor: Actor, companyId: string, tx: Tx): Promise<void> {
    if (!actor.roles.includes('RECRUITER')) evaluationNotFound();
    await this.company.assertRecruiter(actor, companyId, tx);
  }

  async assertInterviewer(
    actor: Actor,
    companyId: string,
    interviewId: string,
    tx: Tx,
  ): Promise<void> {
    if (!actor.roles.includes('INTERVIEWER')) evaluationNotFound();
    const client = this.uow.clientFor(tx);
    const assignment = await client.interviewParticipant.findUnique({
      where: { interviewId_userId: { interviewId, userId: actor.userId } },
      select: { participantRole: true },
    });
    if (assignment?.participantRole !== 'INTERVIEWER') evaluationNotFound();
    const membership = await client.companyMembership.findFirst({
      where: {
        companyId,
        userId: actor.userId,
        active: true,
        user: {
          status: 'ACTIVE',
          emailVerifiedAt: { not: null },
          roles: { some: { role: 'INTERVIEWER' } },
        },
        company: {
          approvalStatus: 'APPROVED',
          memberships: {
            some: {
              active: true,
              role: 'OWNER',
              user: { status: 'ACTIVE', emailVerifiedAt: { not: null } },
            },
          },
        },
      },
      select: { userId: true },
    });
    if (!membership) {
      throw new ForbiddenException({
        code: 'ACTION_FORBIDDEN',
        message: 'Interviewer access is unavailable',
      });
    }
  }
}
