import { randomUUID } from 'node:crypto';
import type { PrismaClient } from '@prisma/client';
import { LocalQuarantineStore, type VerifiedDownloadToken } from './local-quarantine.store';

/** Stores immutable PDF versions in PostgreSQL and reuses the existing signed-download contract. */
export class PostgresQuarantineStore {
  private readonly tokens: LocalQuarantineStore;

  constructor(
    private readonly database: Pick<PrismaClient, '$executeRaw' | '$queryRaw'>,
    options: { signingSecret: string; publicBaseUrl?: string; now?: () => number },
  ) {
    // Only token signing/path validation is reused. No filesystem operation is called.
    this.tokens = new LocalQuarantineStore({ ...options, rootDir: '/rms-postgres-cv' });
  }

  async putNew(objectKey: string, bytes: Uint8Array): Promise<{ versionId: string }> {
    if (bytes.length < 1 || bytes.length > 10 * 1024 * 1024) {
      throw new Error('CV object must contain 1 to 10485760 bytes');
    }
    const versionId = randomUUID();
    await this.tokens.signedDownload(objectKey, versionId, 1);
    await this.database.$executeRaw`
      INSERT INTO cv_object (object_key, version_id, content)
      VALUES (${objectKey}, ${versionId}::uuid, ${Buffer.from(bytes)})
    `;
    return { versionId };
  }

  async readVersion(objectKey: string, versionId: string): Promise<Uint8Array> {
    await this.tokens.signedDownload(objectKey, versionId, 1);
    const rows = await this.database.$queryRaw<Array<{ content: Uint8Array }>>`
      SELECT content FROM cv_object WHERE object_key = ${objectKey} AND version_id = ${versionId}::uuid
    `;
    if (!rows[0]) throw new Error('CV object version not found');
    return new Uint8Array(rows[0].content);
  }

  async deleteVersion(objectKey: string, versionId: string): Promise<void> {
    await this.tokens.signedDownload(objectKey, versionId, 1);
    await this.database.$executeRaw`
      DELETE FROM cv_object WHERE object_key = ${objectKey} AND version_id = ${versionId}::uuid
    `;
  }

  signedDownload(objectKey: string, versionId: string, seconds: number): Promise<string> {
    return this.tokens.signedDownload(objectKey, versionId, seconds);
  }

  verifyToken(token: string): VerifiedDownloadToken | null {
    return this.tokens.verifyToken(token);
  }
}
