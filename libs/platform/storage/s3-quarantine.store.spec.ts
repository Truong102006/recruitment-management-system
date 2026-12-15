import { S3QuarantineStore } from './s3-quarantine.store';

describe('S3QuarantineStore', () => {
  const fixedDate = new Date('2026-12-15T10:00:00.000Z');

  function makeStore(fetchFn: jest.Mock, autoCreateBucket = true): S3QuarantineStore {
    return new S3QuarantineStore({
      endpoint: 'http://127.0.0.1:9000',
      region: 'us-east-1',
      bucket: 'rms-cv',
      accessKeyId: 'rms_local',
      secretAccessKey: 'local_minio_password',
      autoCreateBucket,
      fetchFn,
      now: () => fixedDate,
    });
  }

  it('auto-creates missing bucket once, uploads, reads, and deletes versions', async () => {
    const fetchFn = jest
      .fn()
      .mockResolvedValueOnce(new Response(null, { status: 404 })) // HEAD bucket
      .mockResolvedValueOnce(new Response(null, { status: 200 })) // PUT bucket
      .mockResolvedValueOnce(
        new Response(null, { status: 200, headers: { 'x-amz-version-id': 'v-42' } }),
      ) // PUT object
      .mockResolvedValueOnce(new Response(Buffer.from('%PDF-1.7'), { status: 200 })) // GET object
      .mockResolvedValueOnce(new Response(null, { status: 204 })) // DELETE object
      .mockResolvedValueOnce(new Response(null, { status: 404 })); // DELETE idempotent

    const store = makeStore(fetchFn);
    const put = await store.putNew('cv/u/c/a!1', Buffer.from('%PDF-1.7'));
    expect(put).toEqual({ versionId: 'v-42' });

    const data = await store.readVersion('cv/u/c/a!1', 'v-42');
    expect(Buffer.from(data).toString('ascii')).toBe('%PDF-1.7');
    expect(fetchFn.mock.calls[3]?.[0]).toContain('versionId=v-42');

    await store.deleteVersion('cv/u/c/a!1', 'v-42');
    await store.deleteVersion('cv/u/c/a!1', 'null');
    expect(fetchFn.mock.calls[5]?.[0]).not.toContain('versionId=');
  });

  it('handles existing bucket and null version fallback without versionId header', async () => {
    const fetchFn = jest
      .fn()
      .mockResolvedValueOnce(new Response(null, { status: 200 })) // HEAD bucket
      .mockResolvedValueOnce(new Response(null, { status: 200 })) // PUT object
      .mockResolvedValueOnce(new Response(Buffer.from('ok'), { status: 200 })); // GET object

    const store = makeStore(fetchFn, true);
    const put = await store.putNew('cv/u/c/a', Buffer.from('ok'));
    expect(put).toEqual({ versionId: 'null' });

    await store.readVersion('cv/u/c/a', 'null');
    expect(fetchFn.mock.calls[2]?.[0]).not.toContain('versionId=');
  });

  it('throws on non-ok S3 responses', async () => {
    const storeBadHead = makeStore(
      jest.fn().mockResolvedValue(new Response(null, { status: 500 })),
    );
    await expect(storeBadHead.putNew('cv/x', Buffer.from('a'))).rejects.toThrow('bucket check');

    const storeBadCreate = makeStore(
      jest
        .fn()
        .mockResolvedValueOnce(new Response(null, { status: 404 }))
        .mockResolvedValueOnce(new Response(null, { status: 403 })),
    );
    await expect(storeBadCreate.putNew('cv/x', Buffer.from('a'))).rejects.toThrow(
      'bucket creation',
    );

    const storeNoAuto = makeStore(
      jest
        .fn()
        .mockResolvedValueOnce(new Response(null, { status: 500 }))
        .mockResolvedValueOnce(new Response(null, { status: 404 }))
        .mockResolvedValueOnce(new Response(null, { status: 500 })),
      false,
    );
    await expect(storeNoAuto.putNew('cv/x', Buffer.from('a'))).rejects.toThrow('upload failed');
    await expect(storeNoAuto.readVersion('cv/x', 'v1')).rejects.toThrow('read failed');
    await expect(storeNoAuto.deleteVersion('cv/x', 'v1')).rejects.toThrow('delete failed');
  });

  it('generates SigV4 presigned download URL clamped to 1..300s', async () => {
    const store = makeStore(jest.fn(), false);
    const url = await store.signedDownload('cv/u/c/file.pdf', 'v1', 900);
    expect(url).toContain('http://127.0.0.1:9000/rms-cv/cv/u/c/file.pdf?');
    expect(url).toContain('X-Amz-Algorithm=AWS4-HMAC-SHA256');
    expect(url).toContain('X-Amz-Expires=300');
    expect(url).toContain('X-Amz-Signature=');
    expect(url).toContain('versionId=v1');

    const minUrl = await store.signedDownload('cv/u/c/file.pdf', 'null', -5);
    expect(minUrl).toContain('X-Amz-Expires=1');
    expect(minUrl).not.toContain('versionId=');
  });
});
