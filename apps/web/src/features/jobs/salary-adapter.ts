import type { JobSummaryDto } from '@rms/contracts/public';

type FlatSalary = {
  salaryMin?: number | null;
  salaryMax?: number | null;
  currency?: string | null;
};

/** Adapt the API's flat salary fields to the public frontend job model. */
export function normalizeJobSalary<T extends JobSummaryDto>(job: T & FlatSalary): T {
  if (job.salary) return job;
  const { salaryMin, salaryMax, currency } = job;
  const salary =
    salaryMin != null && salaryMax != null && (currency === 'VND' || currency === 'USD')
      ? { min: salaryMin, max: salaryMax, currency }
      : null;
  return { ...job, salary };
}
