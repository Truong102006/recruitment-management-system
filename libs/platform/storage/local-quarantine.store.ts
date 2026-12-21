import { createHmac, randomUUID, timingSafeEqual } from 'node:crypto';
import { mkdir, readFile, unlink, writeFile } from 'node:fs/promises';
import path from 'node:path';

export interface LocalQuarantineStoreOptions {
  readonly rootDir: string;
  readonly signingSecret: string;
  readonly publicBaseUrl?: string;
  readonly now?: () => number;
}

export interface VerifiedDownloadToken {
  readonly objectKey: string;
  readonly versionId: string;
}

const MAX_SIGNED_TTL_SECONDS = 300;
const VERSION_ID_PATTERN = /^[a-zA-Z0-9._-]+$/;

function clampTtl(seconds: number): number {
  if (!Number.isFinite(seconds) || seconds < 1) return 1;
  return Math.min(MAX_SIGNED_TTL_SECONDS, Math.floor(seconds));
}

function isEnoent(error: unknown): boolean {
  return (
    typeof error === 'object' &&
    error !== null &&
    'code' in error &&
    (error as { code?: unknown }).code === 'ENOENT'
  );
}

/**
 * Immutable local-filesystem quarantine store for development/fallback when S3/MinIO
 * is not enabled. Enforces strict path containment and HMAC-SHA256 signed tokens (<= 300s).
 */
export class LocalQuarantineStore {
  private readonly rootDir: string;
  private readonly signingSecret: string;
  private readonly publicBaseUrl: string;
  private readonly now: () => number;

  constructor(options: LocalQuarantineStoreOptions) {
    if (!options.signingSecret || options.signingSecret.length < 16) {
      throw new Error('LocalQuarantineStore requires a signingSecret of at least 16 characters');
    }
    this.rootDir = path.resolve(options.rootDir);
    this.signingSecret = options.signingSecret;
    this.publicBaseUrl = (options.publicBaseUrl ?? '').replace(/\/+$/, '');
    this.now = options.now ?? (() => Date.now());
  }

  private resolveSafePath(objectKey: string, versionId: string): string {
    if (
      !objectKey ||
      objectKey.includes('\0') ||
      objectKey.startsWith('/') ||
      objectKey.startsWith('\\')
    ) {
      throw new Error('Invalid object key');
    }
    if (!VERSION_ID_PATTERN.test(versionId) || versionId === '.' || versionId === '..') {
      throw new Error('Invalid version identifier');
    }
    const segments = objectKey.split('/');
    if (segments.some((seg) => !seg || seg === '.' || seg === '..' || seg.includes('\\'))) {
      throw new Error('Invalid object key segment');
    }
    const target = path.resolve(this.rootDir, ...segments, `${versionId}.bin`);
    if (!target.startsWith(this.rootDir + path.sep)) {
      throw new Error('Resolved path escapes storage root');
    }
    return target;
  }

  async putNew(objectKey: string, bytes: Uint8Array): Promise<{ versionId: string }> {
    const versionId = randomUUID();
    const target = this.resolveSafePath(objectKey, versionId);
    await mkdir(path.dirname(target), { recursive: true });
    await writeFile(target, bytes, { flag: 'wx', mode: 0o600 });
    return { versionId };
  }

  async readVersion(objectKey: string, versionId: string): Promise<Uint8Array> {
    const target = this.resolveSafePath(objectKey, versionId);
    const data = await readFile(target);
    return new Uint8Array(data);
  }

  async deleteVersion(objectKey: string, versionId: string): Promise<void> {
    const target = this.resolveSafePath(objectKey, versionId);
    try {
      await unlink(target);
    } catch (error) {
      if (!isEnoent(error)) throw error;
    }
  }

  async signedDownload(objectKey: string, versionId: string, seconds: number): Promise<string> {
    this.resolveSafePath(objectKey, versionId);
    const ttl = clampTtl(seconds);
    const payload = Buffer.from(
      JSON.stringify({ k: objectKey, v: versionId, exp: this.now() + ttl * 1000 }),
      'utf8',
    ).toString('base64url');
    const signature = this.sign(payload);
    return `${this.publicBaseUrl}/api/cv/signed/${payload}.${signature}`;
  }

  verifyToken(token: string): VerifiedDownloadToken | null {
    const dotIndex = token.indexOf('.');
    if (dotIndex <= 0 || dotIndex !== token.lastIndexOf('.')) return null;
    const payload = token.slice(0, dotIndex);
    const providedSig = token.slice(dotIndex + 1);
    const expectedSig = this.sign(payload);
    const a = Buffer.from(providedSig, 'utf8');
    const b = Buffer.from(expectedSig, 'utf8');
    if (a.length !== b.length || !timingSafeEqual(a, b)) return null;
    try {
      const parsed = JSON.parse(Buffer.from(payload, 'base64url').toString('utf8')) as {
        k?: unknown;
        v?: unknown;
        exp?: unknown;
      };
      if (
        typeof parsed.k !== 'string' ||
        typeof parsed.v !== 'string' ||
        typeof parsed.exp !== 'number' ||
        parsed.exp <= this.now()
      ) {
        return null;
      }
      this.resolveSafePath(parsed.k, parsed.v);
      return { objectKey: parsed.k, versionId: parsed.v };
    } catch {
      return null;
    }
  }

  private sign(payload: string): string {
    return createHmac('sha256', this.signingSecret).update(payload).digest('base64url');
  }
}
