import type { Prisma } from '@prisma/client';
import type { Actor } from '../../../../../../libs/contracts/backend';
import { ManagedUnitOfWork } from '../../../../../../libs/platform/database/unit-of-work';
import { EvaluationPolicy } from './evaluation.policy';

const actor: Actor = { userId: 'actor', sessionId: 'actor-session', roles: ['INTERVIEWER'] };

describe('EvaluationPolicy', () => {
  it('requires an assigned interviewer with current membership and restricts recruiter access', async () => {
    const client = {
      interviewParticipant: {
        findUnique: jest.fn().mockResolvedValue({ participantRole: 'INTERVIEWER' }),
      },
      companyMembership: { findFirst: jest.fn().mockResolvedValue({ userId: actor.userId }) },
    };
    const uow = new ManagedUnitOfWork<Prisma.TransactionClient>({
      transaction: (work) => work(client as unknown as Prisma.TransactionClient),
    });
    const assertRecruiter = jest.fn();
    const policy = new EvaluationPolicy(uow, { assertRecruiter });
    await uow.run(async (tx) => {
      await expect(policy.assertRecruiter(actor, 'company', tx)).rejects.toMatchObject({
        status: 404,
      });
      const recruiter: Actor = { ...actor, roles: ['RECRUITER'] };
      await policy.assertRecruiter(recruiter, 'company', tx);
      expect(assertRecruiter).toHaveBeenCalledWith(recruiter, 'company', tx);
      await expect(
        policy.assertInterviewer(recruiter, 'company', 'interview', tx),
      ).rejects.toMatchObject({ status: 404 });
      client.interviewParticipant.findUnique.mockResolvedValueOnce(null);
      await expect(
        policy.assertInterviewer(actor, 'company', 'interview', tx),
      ).rejects.toMatchObject({ status: 404 });
      client.interviewParticipant.findUnique.mockResolvedValueOnce({
        participantRole: 'CANDIDATE',
      });
      await expect(
        policy.assertInterviewer(actor, 'company', 'interview', tx),
      ).rejects.toMatchObject({ status: 404 });
      client.companyMembership.findFirst.mockResolvedValueOnce(null);
      await expect(
        policy.assertInterviewer(actor, 'company', 'interview', tx),
      ).rejects.toMatchObject({ status: 403 });
      await expect(
        policy.assertInterviewer(actor, 'company', 'interview', tx),
      ).resolves.toBeUndefined();
      expect(client.companyMembership.findFirst).toHaveBeenLastCalledWith(
        expect.objectContaining({
          where: expect.objectContaining({
            companyId: 'company',
            userId: actor.userId,
            active: true,
          }),
        }),
      );
    });
  });
});
