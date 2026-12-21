import type { PrismaClient } from '@prisma/client';
import { PostgresQuarantineStore } from './postgres-quarantine.store';

describe('PostgresQuarantineStore', () => {
  function fixture() {
    const objects = new Map<string, Uint8Array>();
    const database = {
      $executeRaw: jest.fn(async (sql: TemplateStringsArray, ...args: unknown[]) => {
        const key = `${args[0]}:${args[1]}`;
        if (sql.join('').includes('INSERT'))
          objects.set(key, new Uint8Array(args[2] as Uint8Array));
        else objects.delete(key);
        return 1;
      }),
      $queryRaw: jest.fn(async (_sql: TemplateStringsArray, ...args: unknown[]) => {
        const content = objects.get(`${args[0]}:${args[1]}`);
        return content ? [{ content }] : [];
      }),
    };
    let now = 1700000000000;
    const store = new PostgresQuarantineStore(database as unknown as PrismaClient, {
      signingSecret: 'unit-test-postgres-cv-secret-32bytes',
      now: () => now,
    });
    return {
      store,
      database,
      advance: (milliseconds: number) => {
        now += milliseconds;
      },
    };
  }

  it('keeps multiple byte-exact versions and deletes only the requested version', async () => {
    const { store } = fixture();
    const first = await store.putNew('cloud/cv.pdf', Buffer.from('%PDF-first'));
    const second = await store.putNew('cloud/cv.pdf', Buffer.from('%PDF-second'));
    expect(second.versionId).not.toBe(first.versionId);
    expect(Buffer.from(await store.readVersion('cloud/cv.pdf', first.versionId)).toString()).toBe(
      '%PDF-first',
    );
    await store.deleteVersion('cloud/cv.pdf', first.versionId);
    await expect(store.readVersion('cloud/cv.pdf', first.versionId)).rejects.toThrow('not found');
    expect(Buffer.from(await store.readVersion('cloud/cv.pdf', second.versionId)).toString()).toBe(
      '%PDF-second',
    );
  });

  it('rejects invalid keys and byte limits before querying the database', async () => {
    const { store, database } = fixture();
    await expect(store.putNew('../escape', Buffer.from('x'))).rejects.toThrow();
    await expect(store.putNew('cv/file', Buffer.alloc(0))).rejects.toThrow();
    await expect(store.putNew('cv/file', Buffer.alloc(10485761))).rejects.toThrow();
    expect(database.$executeRaw).not.toHaveBeenCalled();
  });

  it('rejects modified and expired signed URLs and caps their lifetime', async () => {
    const { store, advance } = fixture();
    const { versionId } = await store.putNew('cloud/cv.pdf', Buffer.from('%PDF-first'));
    const url = await store.signedDownload('cloud/cv.pdf', versionId, 9999);
    const token = url.split('/').pop()!;
    expect(store.verifyToken(token)).toEqual({ objectKey: 'cloud/cv.pdf', versionId });
    expect(store.verifyToken(token + 'modified')).toBeNull();
    advance(300000);
    expect(store.verifyToken(token)).toBeNull();
  });
});
