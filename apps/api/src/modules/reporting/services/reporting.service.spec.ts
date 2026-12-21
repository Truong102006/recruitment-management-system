import type { Prisma } from '@prisma/client';
import type { Actor } from '../../../../../../libs/contracts/backend';
import { ManagedUnitOfWork } from '../../../../../../libs/platform/database/unit-of-work';
import { ReportingService } from './reporting.service';

const recruiter: Actor = { userId: 'recruiter', sessionId: 'session-r', roles: ['RECRUITER'] };
const admin: Actor = { userId: 'admin', sessionId: 'session-a', roles: ['ADMIN'] };
const candidate: Actor = { userId: 'candidate', sessionId: 'session-c', roles: ['CANDIDATE'] };
const dates = { from: '2026-12-01T00:00:00Z', to: '2027-01-01T00:00:00Z' };
const row = {
  valid: true,
  asOf: new Date('2027-01-01T00:00:00Z'),
  publishedJobs: 1n,
  submitted: 4n,
  counts: { HIRED: 1 },
};

function fixture() {
  const client = {
    company: { findFirst: jest.fn().mockResolvedValue({ id: 'company' }) },
    jobPost: { findFirst: jest.fn().mockResolvedValue({ id: 'job' }) },
    $queryRaw: jest.fn().mockResolvedValue([row]),
  };
  const uow = new ManagedUnitOfWork<Prisma.TransactionClient>({
    transaction: (work) => work(client as unknown as Prisma.TransactionClient),
  });
  return { client, service: new ReportingService(uow) };
}

describe('ReportingService', () => {
  it('requires a recruiter or admin, a valid date, and a company for recruiters', async () => {
    const { service, client } = fixture();
    await expect(service.cohort(candidate, dates)).rejects.toMatchObject({ status: 403 });
    await expect(service.cohort(admin, { ...dates, from: 'invalid' })).rejects.toMatchObject({
      status: 400,
    });
    await expect(service.cohort(admin, { ...dates, to: 'invalid' })).rejects.toMatchObject({
      status: 400,
    });
    await expect(service.cohort(recruiter, dates)).rejects.toMatchObject({ status: 400 });
    expect(client.$queryRaw).not.toHaveBeenCalled();
  });

  it('scopes a recruiter to an active membership and the job to that company', async () => {
    const { service, client } = fixture();
    const filter = { ...dates, companyId: 'company', jobId: 'job' };
    const result = await service.cohort(recruiter, filter);
    expect(client.company.findFirst).toHaveBeenCalledWith(
      expect.objectContaining({
        where: {
          id: 'company',
          memberships: {
            some: {
              userId: recruiter.userId,
              active: true,
              role: { in: ['OWNER', 'RECRUITER'] },
              user: { status: 'ACTIVE' },
            },
          },
        },
      }),
    );
    expect(client.jobPost.findFirst).toHaveBeenCalledWith({
      where: { id: 'job', companyId: 'company' },
      select: { id: true },
    });
    expect(result).toMatchObject({
      ...filter,
      asOf: row.asOf.toISOString(),
      publishedJobs: 1,
      denominator: 4,
    });
    expect(result.stages).toContainEqual({ status: 'HIRED', count: 1, rate: 25 });
    expect(result.stages).toContainEqual({ status: 'SCREENING', count: 0, rate: 0 });
  });

  it('stops before reading aggregates for an inaccessible company or job', async () => {
    const { service, client } = fixture();
    const filter = { ...dates, companyId: 'company', jobId: 'job' };
    client.company.findFirst.mockResolvedValueOnce(null);
    await expect(service.cohort(recruiter, filter)).rejects.toMatchObject({ status: 404 });
    expect(client.jobPost.findFirst).not.toHaveBeenCalled();
    client.jobPost.findFirst.mockResolvedValueOnce(null);
    await expect(service.cohort(recruiter, filter)).rejects.toMatchObject({ status: 404 });
    expect(client.$queryRaw).not.toHaveBeenCalled();
  });

  it('returns nullable rates for an empty admin cohort and supports optional filters', async () => {
    const { service, client } = fixture();
    client.$queryRaw.mockResolvedValueOnce([{ ...row, submitted: 0n, counts: {} }]);
    const result = await service.cohort(admin, dates);
    expect(result).toMatchObject({ companyId: null, jobId: null, denominator: 0 });
    expect(result.stages).toHaveLength(7);
    expect(result.stages.every((stage) => stage.count === 0 && stage.rate === null)).toBe(true);
    expect(client.company.findFirst).not.toHaveBeenCalled();

    await service.cohort(admin, { ...dates, companyId: 'company' });
    expect(client.company.findFirst).toHaveBeenCalledWith({
      where: { id: 'company' },
      select: { id: true },
    });
    await service.cohort(admin, { ...dates, jobId: 'job' });
    expect(client.jobPost.findFirst).toHaveBeenCalledWith({
      where: { id: 'job' },
      select: { id: true },
    });
  });

  it('rejects the date range when PostgreSQL reports it outside the allowed bounds', async () => {
    const { service, client } = fixture();
    client.$queryRaw.mockResolvedValueOnce([{ ...row, valid: false }]).mockResolvedValueOnce([]);
    for (const to of [dates.from, '2028-01-01T00:00:00Z']) {
      await expect(service.cohort(admin, { ...dates, to })).rejects.toMatchObject({ status: 400 });
    }
  });
});
