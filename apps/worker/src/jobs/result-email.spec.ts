import { PrismaOutboxRepository } from '../../../api/src/modules/notification/repositories/prisma-outbox.repository';
import type { Prisma } from '@prisma/client';
import { ManagedUnitOfWork } from '../../../../libs/platform/database/unit-of-work';
import { PrismaEmailRepository } from '../../../api/src/modules/notification/repositories/prisma-email.repository';
import { defaultWorkerConfig } from '../config/worker.config';
import { EmailDeliveryJob } from './email-delivery.job';

function fixture(templateCode: string) {
  const query = jest.fn().mockResolvedValueOnce([
    {
      id: 'delivery',
      eventId: 'event',
      userId: 'candidate',
      recipientEmail: 'candidate@example.test',
      templateCode,
      attemptCount: 1,
    },
  ]);
  const client = { $queryRaw: query, $executeRaw: jest.fn().mockResolvedValue(1) };
  const uow = new ManagedUnitOfWork<Prisma.TransactionClient>({
    transaction: (work) => work(client as unknown as Prisma.TransactionClient),
  });
  const send = jest.fn().mockResolvedValue({ providerMessageId: 'message' });
  const repo = new PrismaEmailRepository(uow);
  const job = new EmailDeliveryJob(uow, repo, new PrismaOutboxRepository(uow), { send });
  return { query, send, repo, job };
}

describe('BB-D08 public result email', () => {
  it.each(['HIRED', 'REJECTED'])('sends only the public %s result', async (status) => {
    const { job, query, send } = fixture('APPLICATION_RESULT_' + status);
    query.mockResolvedValueOnce([{ message: 'Kết quả\n.Dòng mới', internalReason: 'private' }]);
    await expect(job.runOnce(defaultWorkerConfig)).resolves.toBe(1);
    expect(send.mock.calls[0][0].content.variables).toEqual({
      'Kết quả': status,
      'Thông điệp': 'Kết quả\r\n..Dòng mới',
    });
  });

  it('never falls back to sending IDs if no publication matches the recipient', async () => {
    const { job, query, send, repo } = fixture('APPLICATION_RESULT_HIRED');
    query.mockResolvedValueOnce([]);
    const retry = jest.spyOn(repo, 'scheduleRetry');
    await expect(job.runOnce(defaultWorkerConfig)).resolves.toBe(0);
    expect(send).not.toHaveBeenCalled();
    expect(retry).toHaveBeenCalledTimes(1);
  });
});
