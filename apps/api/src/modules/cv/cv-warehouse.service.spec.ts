import { Logger } from '@nestjs/common';
import type {
  Actor,
  CompanyAccessPort,
  IdentityCandidatePort,
  OutboxPort,
} from '../../../../../libs/contracts/backend';
import { ManagedUnitOfWork } from '../../../../../libs/platform/database/unit-of-work';
import type { CvRecord, CvRepository } from './cv.repository';
import {
  CvWarehouseService,
  normalizePdfFilename,
  type CvSafetyInspector,
  type QuarantineStore,
} from './cv-warehouse.service';

const actor: Actor = { userId: 'candidate', sessionId: 'session', roles: ['CANDIDATE'] };
const recruiter: Actor = { userId: 'recruiter', sessionId: 'session-r', roles: ['RECRUITER'] };
const pdf = Buffer.from('%PDF-1.7\nbody\n%%EOF');
async function* file(bytes: Uint8Array = pdf) {
  yield bytes;
}

function setup() {
  let rows = new Map<string, CvRecord & { originalName?: string }>();
  const events: string[] = [];
  const objects = new Map<string, Uint8Array>();
  let linkedCompanyId: string | null = null;
  const uow = new ManagedUnitOfWork({
    async transaction<T>(
      work: (client: Map<string, CvRecord & { originalName?: string }>) => Promise<T>,
    ): Promise<T> {
      const copy = new Map([...rows].map(([id, row]) => [id, { ...row }]));
      const result = await work(copy);
      rows = copy;
      return result;
    },
  });
  const identity = {
    assertActiveCandidate: jest.fn(async () => ({
      userId: actor.userId,
      name: 'A',
      email: 'a@example.test',
    })),
  } as unknown as IdentityCandidatePort;
  const repository: CvRepository = {
    async reserve(candidateId, cvId, attemptId, name, key, tx) {
      const state = uow.clientFor(tx);
      if ([...state.values()].filter((row) => row.status !== 'DELETED').length >= 20)
        throw new Error('quota');
      const row: CvRecord & { originalName?: string } = {
        id: cvId,
        candidateId,
        versionNo: state.size + 1,
        objectKey: key,
        uploadAttemptId: attemptId,
        status: 'PENDING_UPLOAD',
        storageVersionId: null,
        checksumSha256: null,
        uploadExpiresAt: new Date(Date.now() + 60_000),
        leaseToken: null,
        version: 0,
        originalName: name,
      };
      state.set(cvId, row);
      return row;
    },
    async getOwned(candidateId, cvId, tx) {
      const row = uow.clientFor(tx).get(cvId);
      if (!row || row.candidateId !== candidateId) throw new Error('not found');
      return row;
    },
    async getForWorker(cvId, tx) {
      return uow.clientFor(tx).get(cvId) ?? null;
    },
    async listByCandidate(candidateId, tx) {
      return [...uow.clientFor(tx).values()]
        .filter((row) => row.candidateId === candidateId && row.status !== 'DELETED')
        .map((row) => ({
          id: row.id,
          versionNo: row.versionNo,
          originalName: row.originalName ?? 'resume.pdf',
          sizeBytes: pdf.byteLength,
          mimeType: 'application/pdf',
          status: row.status,
          scanReason: null,
          createdAt: new Date('2026-12-15T00:00:00Z'),
          readyAt: row.status === 'READY' ? new Date('2026-12-15T00:00:01Z') : null,
          applicationCount: 0,
          referenced: false,
        }));
    },
    async findForDownload(cvId, tx) {
      const row = uow.clientFor(tx).get(cvId);
      if (!row) return null;
      return {
        id: row.id,
        candidateId: row.candidateId,
        versionNo: row.versionNo,
        originalName: row.originalName ?? 'resume.pdf',
        objectKey: row.objectKey,
        storageVersionId: row.storageVersionId,
        status: row.status,
      };
    },
    async isLinkedToCompany(_cvId, companyId) {
      return linkedCompanyId === companyId;
    },
    async quarantine(cvId, attemptId, versionId, _size, checksum, tx) {
      const row = uow.clientFor(tx).get(cvId)!;
      if (row.status !== 'PENDING_UPLOAD' || row.uploadAttemptId !== attemptId) return false;
      Object.assign(row, {
        status: 'QUARANTINED',
        storageVersionId: versionId,
        checksumSha256: checksum,
        version: row.version + 1,
      });
      return true;
    },
    async claimScan(cvId, token, tx) {
      const row = uow.clientFor(tx).get(cvId);
      if (!row || row.status !== 'QUARANTINED') return null;
      Object.assign(row, { status: 'SCANNING', leaseToken: token });
      return row;
    },
    async finishScan(cvId, token, outcome, _reason, tx) {
      const row = uow.clientFor(tx).get(cvId)!;
      if (row.leaseToken !== token) return false;
      Object.assign(row, {
        status: outcome === 'TECHNICAL_FAILURE' ? 'QUARANTINED' : outcome,
        leaseToken: null,
      });
      return true;
    },
    async requireReady(candidateId, cvId, tx) {
      const row = await repository.getOwned(candidateId, cvId, tx);
      if (row.status !== 'READY') throw new Error('not ready');
      return {
        cvId,
        candidateId,
        storageVersionId: row.storageVersionId!,
        checksumSha256: row.checksumSha256!,
      };
    },
    async requestDelete(candidateId, cvId, tx) {
      const row = await repository.getOwned(candidateId, cvId, tx);
      row.status = 'DELETE_PENDING';
      return row;
    },
    async finishDelete(cvId, _versionId, tx) {
      uow.clientFor(tx).get(cvId)!.status = 'DELETED';
      return true;
    },
  };
  const store: QuarantineStore = {
    async putNew(key, bytes) {
      objects.set(key, bytes);
      return { versionId: 'object-v1' };
    },
    async readVersion(key) {
      return objects.get(key)!;
    },
    async deleteVersion(key) {
      objects.delete(key);
    },
    async signedDownload(_key, _versionId, seconds) {
      return `https://example.test/cv?ttl=${seconds}`;
    },
  };
  let verdict: 'CLEAN' | 'MALWARE' = 'CLEAN';
  let scannerFails = false;
  let scannerError: unknown = Object.assign(new Error('scanner unavailable'), {
    code: 'ECONNREFUSED',
  });
  const inspector: CvSafetyInspector = {
    async inspect() {
      if (scannerFails) throw scannerError;
      return verdict;
    },
  };
  const outbox: OutboxPort = {
    async append(event) {
      events.push(event.eventType);
    },
  };
  const service = new CvWarehouseService(uow, identity, repository, store, inspector, outbox);
  return {
    service,
    repository,
    rows: () => rows,
    objects,
    events,
    setLinkedCompany: (companyId: string | null) => {
      linkedCompanyId = companyId;
    },
    verdict: (value: 'CLEAN' | 'MALWARE') => {
      verdict = value;
    },
    scannerFails: (err?: unknown) => {
      scannerFails = true;
      if (err !== undefined) scannerError = err;
    },
  };
}

describe('CV warehouse', () => {
  afterEach(() => jest.restoreAllMocks());

  it('reserves an immutable attempt, quarantines upload, scans and permits owner download', async () => {
    const h = setup();
    const init = await h.service.initiate(actor, 'resume.pdf');
    expect((await h.service.assertOwned(actor, init.cvId)).id).toBe(init.cvId);
    await expect(h.service.download(actor, init.cvId)).rejects.toThrow();
    await h.service.upload(
      actor,
      init.cvId,
      init.attemptId,
      'application/pdf; charset=binary',
      file(),
    );
    expect(h.events).toEqual(['cv.scan_requested']);
    await expect(
      h.service.upload(actor, init.cvId, init.attemptId, 'application/pdf', file()),
    ).rejects.toThrow();
    expect(await h.service.scan(init.cvId)).toBe('READY');
    expect(await h.service.download(actor, init.cvId)).toContain('ttl=300');
    const listed = await h.service.list(actor);
    expect(listed).toHaveLength(1);
    expect(listed[0]?.status).toBe('READY');
  });

  it('keeps technical scanner failure quarantined with structured warning log (CR-DEF-09)', async () => {
    const warnSpy = jest.spyOn(Logger.prototype, 'warn').mockImplementation(() => undefined);
    const a = setup();
    const first = await a.service.initiate(actor, 'resume.pdf');
    await a.service.upload(actor, first.cvId, first.attemptId, 'application/pdf', file());
    a.scannerFails();
    expect(await a.service.scan(first.cvId)).toBe('TECHNICAL_FAILURE');
    expect(a.rows().get(first.cvId)?.status).toBe('QUARANTINED');
    expect(warnSpy).toHaveBeenCalledWith(expect.stringContaining('cv.scan.technical_failure'));
    expect(warnSpy).toHaveBeenCalledWith(expect.stringContaining('ECONNREFUSED'));

    const b = setup();
    const second = await b.service.initiate(actor, 'resume.pdf');
    await b.service.upload(actor, second.cvId, second.attemptId, 'application/pdf', file());
    b.verdict('MALWARE');
    expect(await b.service.scan(second.cvId)).toBe('REJECTED');
  });

  it('verifies ownership and active attempt BEFORE reading upload stream into RAM (CR-DEF-03)', async () => {
    const h = setup();
    let streamRead = false;
    async function* trackingStream() {
      streamRead = true;
      yield pdf;
    }
    await expect(
      h.service.upload(actor, 'missing-cv', 'bad-attempt', 'application/pdf', trackingStream()),
    ).rejects.toThrow('not found');
    expect(streamRead).toBe(false);

    const init = await h.service.initiate(actor, 'resume.pdf');
    await expect(
      h.service.upload(actor, init.cvId, 'wrong-attempt', 'application/pdf', trackingStream()),
    ).rejects.toMatchObject({ code: 'STATE_CONFLICT' });
    expect(streamRead).toBe(false);
  });

  it('guards against null storageVersionId without non-null assertion (CR-DEF-03)', async () => {
    const h = setup();
    const init = await h.service.initiate(actor, 'resume.pdf');
    const row = h.rows().get(init.cvId)!;
    row.status = 'READY';
    row.storageVersionId = null;
    row.checksumSha256 = 'abc';
    await expect(h.service.download(actor, init.cvId)).rejects.toMatchObject({
      code: 'STATE_CONFLICT',
    });
  });

  it('counts Unicode code points for filename length (BR18 / CR-B-NEW-06)', () => {
    // 251 surrogate-pair emoji code points + ".pdf" (4) = 255 code points (506 UTF-16 code units)
    const maxEmojiName = `${'📄'.repeat(251)}.pdf`;
    expect(normalizePdfFilename(maxEmojiName)).toBe(maxEmojiName);
    expect(() => normalizePdfFilename(`${'📄'.repeat(252)}.pdf`)).toThrow();
    expect(() => normalizePdfFilename('resume.docx')).toThrow();
  });

  it('enforces recruiter scope when generating download URLs', async () => {
    const h = setup();
    const init = await h.service.initiate(actor, 'resume.pdf');
    await h.service.upload(actor, init.cvId, init.attemptId, 'application/pdf', file());
    await h.service.scan(init.cvId);

    const companyAccess: CompanyAccessPort = {
      assertRecruiter: jest.fn(async (_a, companyId) => ({
        companyId,
        permission: 'RECRUITER' as const,
        membershipId: 'm1',
      })),
    };
    await expect(
      h.service.downloadForRecruiter(recruiter, init.cvId, 'comp-1', companyAccess),
    ).rejects.toMatchObject({ code: 'RESOURCE_NOT_FOUND' });

    h.setLinkedCompany('comp-1');
    expect(
      await h.service.downloadForRecruiter(recruiter, init.cvId, 'comp-1', companyAccess),
    ).toContain('ttl=300');

    const mismatchAccess: CompanyAccessPort = {
      assertRecruiter: jest.fn(async () => ({
        companyId: 'comp-other',
        permission: 'RECRUITER' as const,
        membershipId: 'm2',
      })),
    };
    await expect(
      h.service.downloadForRecruiter(recruiter, init.cvId, 'comp-1', mismatchAccess),
    ).rejects.toMatchObject({ code: 'RESOURCE_NOT_FOUND' });

    h.rows().get(init.cvId)!.status = 'QUARANTINED';
    await expect(
      h.service.downloadForRecruiter(recruiter, init.cvId, 'comp-1', companyAccess),
    ).rejects.toMatchObject({ code: 'STATE_CONFLICT' });
  });

  it('rejects invalid MIME, empty, oversized and non-PDF bytes before storing an object', async () => {
    const h = setup();
    const init = await h.service.initiate(actor, 'resume.pdf');
    await expect(
      h.service.upload(actor, init.cvId, init.attemptId, 'text/plain', file()),
    ).rejects.toMatchObject({ code: 'UNSUPPORTED_MEDIA_TYPE' });
    await expect(
      h.service.upload(actor, init.cvId, init.attemptId, 'application/pdf', file(Buffer.alloc(0))),
    ).rejects.toMatchObject({ code: 'UNSUPPORTED_MEDIA_TYPE' });
    await expect(
      h.service.upload(
        actor,
        init.cvId,
        init.attemptId,
        'application/pdf',
        file(Buffer.alloc(10_485_761)),
      ),
    ).rejects.toMatchObject({ code: 'FILE_TOO_LARGE' });
    await expect(
      h.service.upload(
        actor,
        init.cvId,
        init.attemptId,
        'application/pdf',
        file(Buffer.from('not pdf')),
      ),
    ).rejects.toMatchObject({ code: 'UNSUPPORTED_MEDIA_TYPE' });
    expect(h.objects.size).toBe(0);
  });

  it('deletes an unreferenced object using only the CV ID from the event', async () => {
    const h = setup();
    const init = await h.service.initiate(actor, 'resume.pdf');
    await h.service.upload(actor, init.cvId, init.attemptId, 'application/pdf', file());
    await h.service.scan(init.cvId);
    await h.service.requestDelete(actor, init.cvId);
    expect(h.events).toEqual(['cv.scan_requested', 'cv.delete_requested']);
    expect(await h.service.deleteObject(init.cvId)).toBe(true);
    expect(h.rows().get(init.cvId)?.status).toBe('DELETED');
    expect(h.objects.size).toBe(0);
    expect(await h.service.deleteObject(init.cvId)).toBe(false);
  });
});
