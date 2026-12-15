import {
  BadRequestException,
  ForbiddenException,
  Inject,
  Injectable,
  NotFoundException,
} from '@nestjs/common';
import { Prisma } from '@prisma/client';
import type { Actor } from '../../../../../../libs/contracts/backend';
import {
  ManagedUnitOfWork,
  UNIT_OF_WORK,
} from '../../../../../../libs/platform/database/unit-of-work';

const STAGES = [
  'SCREENING',
  'SHORTLISTED',
  'INTERVIEW_SCHEDULED',
  'INTERVIEWED',
  'HIRED',
  'REJECTED',
  'WITHDRAWN',
] as const;
const REPORT_ROLES = ['OWNER', 'RECRUITER'];

interface CohortFilters {
  from: string;
  to: string;
  companyId?: string;
  jobId?: string;
}

interface CohortRow {
  valid: boolean;
  asOf: Date;
  publishedJobs: bigint;
  submitted: bigint;
  counts: Partial<Record<(typeof STAGES)[number], number>>;
}

function scopeNotFound(): never {
  throw new NotFoundException({ code: 'RESOURCE_NOT_FOUND', message: 'Reporting scope not found' });
}

@Injectable()
export class ReportingService {
  constructor(
    @Inject(UNIT_OF_WORK) private readonly uow: ManagedUnitOfWork<Prisma.TransactionClient>,
  ) {}

  async cohort(actor: Actor, filter: CohortFilters) {
    const { from, to, companyId, jobId } = filter;
    const isAdmin = actor.roles.includes('ADMIN');
    if (!isAdmin && !actor.roles.includes('RECRUITER')) {
      throw new ForbiddenException({
        code: 'ACTION_FORBIDDEN',
        message: 'Statistics require recruiter or admin access',
      });
    }
    if (!Number.isFinite(Date.parse(from)) || !Number.isFinite(Date.parse(to))) {
      throw new BadRequestException({
        code: 'VALIDATION_FAILED',
        message: 'Invalid reporting timestamp',
      });
    }
    if (!isAdmin && !companyId) {
      throw new BadRequestException({
        code: 'VALIDATION_FAILED',
        message: 'A company is required for recruiter statistics',
      });
    }
    return this.uow.run(async (tx) => {
      const client = this.uow.clientFor(tx);
      if (companyId) {
        const scopedCompany = await client.company.findFirst({
          where: {
            id: companyId,
            ...(isAdmin
              ? {}
              : {
                  memberships: {
                    some: {
                      userId: actor.userId,
                      active: true,
                      role: { in: REPORT_ROLES },
                      user: { status: 'ACTIVE' },
                    },
                  },
                }),
          },
          select: { id: true },
        });
        if (!scopedCompany) scopeNotFound();
      }
      if (jobId) {
        const job = await client.jobPost.findFirst({
          where: { id: jobId, ...(companyId ? { companyId } : {}) },
          select: { id: true },
        });
        if (!job) scopeNotFound();
      }
      const companyFilter = companyId
        ? Prisma.sql`AND j.company_id = ${companyId}::uuid`
        : Prisma.empty;
      const jobFilter = jobId ? Prisma.sql`AND j.id = ${jobId}::uuid` : Prisma.empty;
      const [row] = await client.$queryRaw<CohortRow[]>`
        WITH request AS (
          SELECT ${from}::timestamptz AS start_at, ${to}::timestamptz AS end_at,
                 statement_timestamp() AS as_of
        ), bounds AS (
          SELECT *, start_at < end_at AND end_at - start_at <= interval '366 days' AS valid
          FROM request
        ), jobs AS (
          SELECT j.id, j.published_at FROM job_post j WHERE true ${companyFilter} ${jobFilter}
        ), cohort AS (
          SELECT a.id FROM application a JOIN jobs j ON j.id = a.job_id CROSS JOIN bounds b
          WHERE b.valid AND a.submitted_at >= b.start_at AND a.submitted_at < b.end_at
        ), milestones AS (
          SELECT h.to_status AS status, COUNT(DISTINCT h.application_id) AS reached
          FROM cohort c JOIN application_history h ON h.application_id = c.id CROSS JOIN bounds b
          WHERE h.created_at <= b.as_of AND h.to_status IN (${Prisma.join(STAGES)})
          GROUP BY h.to_status
        )
        SELECT b.valid, b.as_of AS "asOf",
          (SELECT count(*) FROM jobs j WHERE b.valid AND j.published_at >= b.start_at AND j.published_at < b.end_at) AS "publishedJobs",
          (SELECT count(*) FROM cohort) AS submitted,
          COALESCE((SELECT jsonb_object_agg(status, reached) FROM milestones), '{}'::jsonb) AS counts
        FROM bounds b
      `;
      if (!row?.valid) {
        throw new BadRequestException({
          code: 'VALIDATION_FAILED',
          message: 'Use from < to and a range of at most 366 days',
        });
      }
      const denominator = Number(row.submitted);
      return {
        from,
        to,
        companyId: companyId ?? null,
        jobId: jobId ?? null,
        asOf: row.asOf.toISOString(),
        publishedJobs: Number(row.publishedJobs),
        denominator,
        stages: STAGES.map((status) => {
          const count = row.counts[status] ?? 0;
          return { status, count, rate: denominator === 0 ? null : (100 * count) / denominator };
        }),
      };
    });
  }
}
