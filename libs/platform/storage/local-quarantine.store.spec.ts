import { mkdtemp, rm } from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import { LocalQuarantineStore } from './local-quarantine.store';

describe('LocalQuarantineStore', () => {
  let rootDir: string;
  let nowMs: number;
  let store: LocalQuarantineStore;

  beforeEach(async () => {
    rootDir = await mkdtemp(path.join(os.tmpdir(), 'rms-cv-store-test-'));
    nowMs = 1_700_000_000_000;
    store = new LocalQuarantineStore({
      rootDir,
      signingSecret: 'unit-test-signing-secret-32bytes',
      now: () => nowMs,
    });
  });

  afterEach(async () => {
    await rm(rootDir, { recursive: true, force: true });
  });

  it('rejects short signing secrets', () => {
    expect(() => new LocalQuarantineStore({ rootDir, signingSecret: 'short' })).toThrow();
  });

  it('stores, reads, and idempotently deletes immutable object versions', async () => {
    const payload = Buffer.from('%PDF-1.7\nhello\n%%EOF');
    const { versionId } = await store.putNew('cv/user-1/cv-1/att-1', payload);
    const read = await store.readVersion('cv/user-1/cv-1/att-1', versionId);
    expect(Buffer.from(read).equals(payload)).toBe(true);

    await store.deleteVersion('cv/user-1/cv-1/att-1', versionId);
    await expect(store.readVersion('cv/user-1/cv-1/att-1', versionId)).rejects.toThrow();
    await expect(store.deleteVersion('cv/user-1/cv-1/att-1', versionId)).resolves.toBeUndefined();
  });

  it('blocks path traversal keys and invalid version IDs', async () => {
    const payload = Buffer.from('x');
    await expect(store.putNew('../escape', payload)).rejects.toThrow();
    await expect(store.putNew('/abs/path', payload)).rejects.toThrow();
    await expect(store.putNew('cv/a\\b', payload)).rejects.toThrow();
    await expect(store.putNew('', payload)).rejects.toThrow();
    await expect(store.readVersion('cv/ok', '../bad')).rejects.toThrow();
    await expect(store.readVersion('cv/ok', '..')).rejects.toThrow();
  });

  it('creates signed download URLs clamped to 1..300s and verifies/expires tokens', async () => {
    const storeWithBase = new LocalQuarantineStore({
      rootDir,
      signingSecret: 'unit-test-signing-secret-32bytes',
      publicBaseUrl: 'http://127.0.0.1:3000/',
      now: () => nowMs,
    });
    const url = await storeWithBase.signedDownload('cv/u/c/a', 'v1', 9999);
    expect(url.startsWith('http://127.0.0.1:3000/api/cv/signed/')).toBe(true);
    const token = url.split('/').pop()!;
    expect(storeWithBase.verifyToken(token)).toEqual({ objectKey: 'cv/u/c/a', versionId: 'v1' });

    // Expired at 300s boundary
    nowMs += 300_000;
    expect(storeWithBase.verifyToken(token)).toBeNull();

    // Non-positive TTL clamps to 1s
    const shortUrl = await store.signedDownload('cv/u/c/a', 'v1', 0);
    const shortToken = shortUrl.split('/').pop()!;
    expect(store.verifyToken(shortToken)).toEqual({ objectKey: 'cv/u/c/a', versionId: 'v1' });
    nowMs += 1_000;
    expect(store.verifyToken(shortToken)).toBeNull();

    // Tampered and malformed tokens
    expect(store.verifyToken('no-dot')).toBeNull();
    expect(store.verifyToken('a.b.c')).toBeNull();
    expect(store.verifyToken(`${shortToken}x`)).toBeNull();
  });
});
