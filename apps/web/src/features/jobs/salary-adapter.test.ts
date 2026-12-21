import { describe, expect, it } from 'vitest';
import type { JobSummaryDto } from '@rms/contracts/public';
import { normalizeJobSalary } from './salary-adapter';

describe('normalizeJobSalary', () => {
  it('maps the flat API salary including zero', () => {
    const job = { id: 'job', salaryMin: 0, salaryMax: 0, currency: 'VND' } as unknown as JobSummaryDto;
    expect(normalizeJobSalary(job).salary).toEqual({ min: 0, max: 0, currency: 'VND' });
  });

  it('keeps a nested salary from existing clients and recognizes negotiable salary', () => {
    const salary = { min: 10, max: 20, currency: 'USD' } as const;
    const nested = { salary } as JobSummaryDto;
    expect(normalizeJobSalary(nested).salary).toEqual(salary);
    const negotiable = { salaryMin: null, salaryMax: null, currency: null } as unknown as JobSummaryDto;
    expect(normalizeJobSalary(negotiable).salary).toBeNull();
  });
});
