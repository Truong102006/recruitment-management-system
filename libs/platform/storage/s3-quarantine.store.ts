import { createHash, createHmac } from 'node:crypto';

export type FetchLike = (input: string, init?: RequestInit) => Promise<Response>;

export interface S3QuarantineStoreOptions {
  readonly endpoint: string;
  readonly region: string;
  readonly bucket: string;
  readonly accessKeyId: string;
  readonly secretAccessKey: string;
  readonly autoCreateBucket?: boolean;
  readonly fetchFn?: FetchLike;
  readonly now?: () => Date;
}

const MAX_SIGNED_TTL_SECONDS = 300;
const EMPTY_SHA256 = 'e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855';

function sha256Hex(data: string | Uint8Array): string {
  return createHash('sha256').update(data).digest('hex');
}

function hmac(key: Buffer | string, data: string): Buffer {
  return createHmac('sha256', key).update(data, 'utf8').digest();
}

function encodeRfc3986(value: string): string {
  return encodeURIComponent(value).replace(
    /[!'()*]/g,
    (ch) => `%${ch.charCodeAt(0).toString(16).toUpperCase()}`,
  );
}

function encodePath(objectKey: string): string {
  return objectKey
    .split('/')
    .map((segment) => encodeRfc3986(segment))
    .join('/');
}

function formatAmzDate(date: Date): { amzDate: string; dateStamp: string } {
  const iso = date.toISOString().replace(/[:-]|\.\d{3}/g, '');
  return { amzDate: iso, dateStamp: iso.slice(0, 8) };
}

function canonicalQuery(params: ReadonlyArray<readonly [string, string]>): string {
  return [...params]
    .map(([k, v]) => [encodeRfc3986(k), encodeRfc3986(v)] as const)
    .sort(([ka, va], [kb, vb]) => (ka === kb ? va.localeCompare(vb) : ka.localeCompare(kb)))
    .map(([k, v]) => `${k}=${v}`)
    .join('&');
}

function clampTtl(seconds: number): number {
  if (!Number.isFinite(seconds) || seconds < 1) return 1;
  return Math.min(MAX_SIGNED_TTL_SECONDS, Math.floor(seconds));
}

/**
 * Dependency-free S3/MinIO quarantine store using AWS Signature Version 4 (path-style).
 */
export class S3QuarantineStore {
  private readonly endpointUrl: URL;
  private readonly endpointBase: string;
  private readonly hostHeader: string;
  private readonly region: string;
  private readonly bucket: string;
  private readonly accessKeyId: string;
  private readonly secretAccessKey: string;
  private readonly autoCreateBucket: boolean;
  private readonly fetchFn: FetchLike;
  private readonly now: () => Date;
  private bucketReady = false;

  constructor(options: S3QuarantineStoreOptions) {
    this.endpointUrl = new URL(options.endpoint);
    this.endpointBase = `${this.endpointUrl.protocol}//${this.endpointUrl.host}`;
    this.hostHeader = this.endpointUrl.host;
    this.region = options.region;
    this.bucket = encodeRfc3986(options.bucket);
    this.accessKeyId = options.accessKeyId;
    this.secretAccessKey = options.secretAccessKey;
    this.autoCreateBucket = options.autoCreateBucket ?? false;
    this.fetchFn = options.fetchFn ?? fetch;
    this.now = options.now ?? (() => new Date());
  }

  private signingKey(dateStamp: string): Buffer {
    const kDate = hmac(`AWS4${this.secretAccessKey}`, dateStamp);
    const kRegion = hmac(kDate, this.region);
    const kService = hmac(kRegion, 's3');
    return hmac(kService, 'aws4_request');
  }

  private async sendSigned(
    method: 'HEAD' | 'GET' | 'PUT' | 'DELETE',
    canonicalUri: string,
    queryParams: ReadonlyArray<readonly [string, string]>,
    body?: Uint8Array,
    contentType?: string,
  ): Promise<Response> {
    const { amzDate, dateStamp } = formatAmzDate(this.now());
    const payloadHash = body ? sha256Hex(body) : EMPTY_SHA256;
    const query = canonicalQuery(queryParams);
    const canonicalHeaders =
      `host:${this.hostHeader}\n` +
      `x-amz-content-sha256:${payloadHash}\n` +
      `x-amz-date:${amzDate}\n`;
    const signedHeaders = 'host;x-amz-content-sha256;x-amz-date';
    const canonicalRequest = [
      method,
      canonicalUri,
      query,
      canonicalHeaders,
      signedHeaders,
      payloadHash,
    ].join('\n');
    const credentialScope = `${dateStamp}/${this.region}/s3/aws4_request`;
    const stringToSign = [
      'AWS4-HMAC-SHA256',
      amzDate,
      credentialScope,
      sha256Hex(canonicalRequest),
    ].join('\n');
    const signature = hmac(this.signingKey(dateStamp), stringToSign).toString('hex');
    const headers: Record<string, string> = {
      'x-amz-date': amzDate,
      'x-amz-content-sha256': payloadHash,
      authorization: `AWS4-HMAC-SHA256 Credential=${this.accessKeyId}/${credentialScope}, SignedHeaders=${signedHeaders}, Signature=${signature}`,
    };
    if (contentType) headers['content-type'] = contentType;
    const url = `${this.endpointBase}${canonicalUri}${query ? `?${query}` : ''}`;
    return this.fetchFn(url, { method, headers, body: body ? Buffer.from(body) : undefined });
  }

  private async ensureBucket(): Promise<void> {
    if (!this.autoCreateBucket || this.bucketReady) return;
    const uri = `/${this.bucket}`;
    const head = await this.sendSigned('HEAD', uri, []);
    if (head.ok) {
      this.bucketReady = true;
      return;
    }
    if (head.status !== 404) {
      throw new Error(`S3 bucket check failed with status ${head.status}`);
    }
    const created = await this.sendSigned('PUT', uri, []);
    if (!created.ok && created.status !== 409) {
      throw new Error(`S3 bucket creation failed with status ${created.status}`);
    }
    this.bucketReady = true;
  }

  async putNew(objectKey: string, bytes: Uint8Array): Promise<{ versionId: string }> {
    await this.ensureBucket();
    const uri = `/${this.bucket}/${encodePath(objectKey)}`;
    const res = await this.sendSigned('PUT', uri, [], bytes, 'application/pdf');
    if (!res.ok) {
      throw new Error(`S3 upload failed with status ${res.status}`);
    }
    return { versionId: res.headers.get('x-amz-version-id') ?? 'null' };
  }

  async readVersion(objectKey: string, versionId: string): Promise<Uint8Array> {
    const uri = `/${this.bucket}/${encodePath(objectKey)}`;
    const query: Array<[string, string]> = versionId !== 'null' ? [['versionId', versionId]] : [];
    const res = await this.sendSigned('GET', uri, query);
    if (!res.ok) {
      throw new Error(`S3 read failed with status ${res.status}`);
    }
    return new Uint8Array(await res.arrayBuffer());
  }

  async deleteVersion(objectKey: string, versionId: string): Promise<void> {
    const uri = `/${this.bucket}/${encodePath(objectKey)}`;
    const query: Array<[string, string]> = versionId !== 'null' ? [['versionId', versionId]] : [];
    const res = await this.sendSigned('DELETE', uri, query);
    if (!res.ok && res.status !== 404) {
      throw new Error(`S3 delete failed with status ${res.status}`);
    }
  }

  async signedDownload(objectKey: string, versionId: string, seconds: number): Promise<string> {
    const ttl = clampTtl(seconds);
    const { amzDate, dateStamp } = formatAmzDate(this.now());
    const credentialScope = `${dateStamp}/${this.region}/s3/aws4_request`;
    const canonicalUri = `/${this.bucket}/${encodePath(objectKey)}`;
    const params: Array<[string, string]> = [
      ['X-Amz-Algorithm', 'AWS4-HMAC-SHA256'],
      ['X-Amz-Credential', `${this.accessKeyId}/${credentialScope}`],
      ['X-Amz-Date', amzDate],
      ['X-Amz-Expires', String(ttl)],
      ['X-Amz-SignedHeaders', 'host'],
    ];
    if (versionId !== 'null') params.push(['versionId', versionId]);
    const query = canonicalQuery(params);
    const canonicalRequest = [
      'GET',
      canonicalUri,
      query,
      `host:${this.hostHeader}\n`,
      'host',
      'UNSIGNED-PAYLOAD',
    ].join('\n');
    const stringToSign = [
      'AWS4-HMAC-SHA256',
      amzDate,
      credentialScope,
      sha256Hex(canonicalRequest),
    ].join('\n');
    const signature = hmac(this.signingKey(dateStamp), stringToSign).toString('hex');
    return `${this.endpointBase}${canonicalUri}?${query}&X-Amz-Signature=${signature}`;
  }
}
