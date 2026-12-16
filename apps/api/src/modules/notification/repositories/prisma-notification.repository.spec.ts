import type { Prisma } from '@prisma/client';
import type {
  ManagedUnitOfWork,
  TransactionContext,
} from '../../../../../../libs/platform/database/unit-of-work';
import { PrismaNotificationRepository } from './prisma-notification.repository';

describe('PrismaNotificationRepository — CR-D-NEW-02 boundary truncation', () => {
  const tx = {} as TransactionContext;

  function createRepo() {
    const $executeRaw = jest.fn().mockResolvedValue(1);
    const uow = {
      clientFor: jest.fn().mockReturnValue({ $executeRaw }),
    } as unknown as ManagedUnitOfWork<Prisma.TransactionClient>;
    return { repo: new PrismaNotificationRepository(uow), $executeRaw };
  }

  function insertedContent($executeRaw: jest.Mock): string {
    const [, ...values] = $executeRaw.mock.calls[0] as [TemplateStringsArray, ...unknown[]];
    // VALUES (id, userId, eventId, title, content, targetType, targetId, now())
    return values[4] as string;
  }

  it('preserves content with exactly 1000 Unicode code points (including surrogate pairs)', async () => {
    const { repo, $executeRaw } = createRepo();
    const exact = '🎉'.repeat(1000);

    await repo.createNotification(
      {
        userId: 'user-1',
        eventId: 'evt-1',
        title: 'Kết quả ứng tuyển',
        content: exact,
        targetType: 'APPLICATION',
        targetId: 'app-1',
      },
      tx,
    );

    const saved = insertedContent($executeRaw);
    expect(Array.from(saved)).toHaveLength(1000);
    expect(saved).toBe(exact);
    expect(saved.endsWith('…')).toBe(false);
  });

  it('truncates 1001 Unicode code points to 999 code points plus ellipsis without splitting surrogate pairs', async () => {
    const { repo, $executeRaw } = createRepo();
    const overByOne = '🎉'.repeat(1001);

    await repo.createNotification(
      {
        userId: 'user-1',
        eventId: 'evt-2',
        title: 'Kết quả ứng tuyển',
        content: overByOne,
        targetType: 'APPLICATION',
        targetId: 'app-1',
      },
      tx,
    );

    const saved = insertedContent($executeRaw);
    const chars = Array.from(saved);
    expect(chars).toHaveLength(1000);
    expect(saved).toBe('🎉'.repeat(999) + '…');
  });

  it('truncates 3000 ASCII characters to 999 characters plus ellipsis', async () => {
    const { repo, $executeRaw } = createRepo();
    const longText = 'A'.repeat(3000);

    await repo.createNotification(
      {
        userId: 'user-1',
        eventId: 'evt-3',
        title: 'Thông báo dài',
        content: longText,
        targetType: 'APPLICATION',
        targetId: 'app-1',
      },
      tx,
    );

    const saved = insertedContent($executeRaw);
    expect(Array.from(saved)).toHaveLength(1000);
    expect(saved).toBe('A'.repeat(999) + '…');
  });
});
