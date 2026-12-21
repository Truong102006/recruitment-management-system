import type { Prisma } from '@prisma/client';
import type { ManagedUnitOfWork, TransactionContext } from '../../../../libs/platform/database/unit-of-work';
import type { PrismaEmailRepository } from '../../../api/src/modules/notification/repositories/prisma-email.repository';
import type { PrismaNotificationRepository } from '../../../api/src/modules/notification/repositories/prisma-notification.repository';
import type { OutboxEventRecord } from '../../../api/src/modules/notification/repositories/prisma-outbox.repository';
import { EventConsumerRegistry } from './event-consumer.registry';

describe('EventConsumerRegistry — application.result_published', () => {
  const tx = {} as TransactionContext;

  function makeEvent(applicationId = 'app-1'): OutboxEventRecord {
    return {
      id: 'evt-1',
      eventType: 'application.result_published',
      aggregateType: 'Application',
      aggregateId: applicationId,
      aggregateVersion: 1,
      schemaVersion: 1,
      payload: {
        applicationId,
        internalReason: 'secret-rejection-fixture',
        scorecard: 'secret-scorecard-fixture',
      },
      status: 'PROCESSING',
      attemptCount: 1,
      lockedUntil: null,
      leaseToken: null,
      nextRetryAt: new Date(),
      lastErrorCode: null,
      processedAt: null,
      createdAt: new Date(),
    };
  }

  function setup(rows: unknown[]) {
    const $queryRaw = jest.fn().mockResolvedValue(rows);
    const uow = {
      clientFor: jest.fn().mockReturnValue({ $queryRaw }),
    } as unknown as ManagedUnitOfWork<Prisma.TransactionClient>;
    const notificationRepo = {
      createNotification: jest.fn().mockResolvedValue(undefined),
    } as unknown as PrismaNotificationRepository;
    const emailRepo = {
      createDelivery: jest.fn().mockResolvedValue(undefined),
    } as unknown as PrismaEmailRepository;
    const registry = new EventConsumerRegistry(uow, notificationRepo, emailRepo);
    return { registry, $queryRaw, notificationRepo, emailRepo };
  }

  it('creates public notification and HIRED email delivery for hired candidate', async () => {
    const { registry, notificationRepo, emailRepo } = setup([
      {
        candidate_id: 'cand-1',
        candidate_email: 'candidate@example.test',
        result_message: 'Chúc mừng bạn trúng tuyển vị trí Backend.',
        status: 'HIRED',
      },
    ]);

    await registry.consume(makeEvent(), tx);

    expect(notificationRepo.createNotification).toHaveBeenCalledWith(
      {
        userId: 'cand-1',
        eventId: 'evt-1',
        title: 'Chúc mừng! Bạn đã trúng tuyển',
        content: 'Chúc mừng bạn trúng tuyển vị trí Backend.',
        targetType: 'APPLICATION',
        targetId: 'app-1',
      },
      tx,
    );
    expect(emailRepo.createDelivery).toHaveBeenCalledWith(
      {
        eventId: 'evt-1',
        userId: 'cand-1',
        templateCode: 'APPLICATION_RESULT_HIRED',
        recipientEmail: 'candidate@example.test',
      },
      tx,
    );
  });

  it('creates public notification and REJECTED email delivery without leaking internal reasons', async () => {
    const { registry, notificationRepo, emailRepo } = setup([
      {
        candidate_id: 'cand-2',
        candidate_email: 'rejected@example.test',
        result_message: 'Cảm ơn bạn đã tham gia phỏng vấn.',
        status: 'REJECTED',
      },
    ]);

    await registry.consume(makeEvent('app-2'), tx);

    expect(notificationRepo.createNotification).toHaveBeenCalledWith(
      {
        userId: 'cand-2',
        eventId: 'evt-1',
        title: 'Kết quả ứng tuyển',
        content: 'Cảm ơn bạn đã tham gia phỏng vấn.',
        targetType: 'APPLICATION',
        targetId: 'app-2',
      },
      tx,
    );
    const notifCall = (notificationRepo.createNotification as jest.Mock).mock.calls[0][0];
    expect(JSON.stringify(notifCall)).not.toContain('secret-rejection-fixture');
    expect(JSON.stringify(notifCall)).not.toContain('secret-scorecard-fixture');

    expect(emailRepo.createDelivery).toHaveBeenCalledWith(
      {
        eventId: 'evt-1',
        userId: 'cand-2',
        templateCode: 'APPLICATION_RESULT_REJECTED',
        recipientEmail: 'rejected@example.test',
      },
      tx,
    );
  });

  it('skips email delivery when candidate email is null and does not crash when application is missing', async () => {
    const noEmail = setup([
      {
        candidate_id: 'cand-3',
        candidate_email: null,
        result_message: null,
        status: 'REJECTED',
      },
    ]);
    await noEmail.registry.consume(makeEvent('app-3'), tx);
    expect(noEmail.notificationRepo.createNotification).toHaveBeenCalledWith(
      expect.objectContaining({
        userId: 'cand-3',
        content: 'Kết quả ứng tuyển của bạn đã được công bố.',
      }),
      tx,
    );
    expect(noEmail.emailRepo.createDelivery).not.toHaveBeenCalled();

    const missing = setup([]);
    await expect(missing.registry.consume(makeEvent('missing'), tx)).resolves.toBeUndefined();
    expect(missing.notificationRepo.createNotification).not.toHaveBeenCalled();
    expect(missing.emailRepo.createDelivery).not.toHaveBeenCalled();
  });
});
