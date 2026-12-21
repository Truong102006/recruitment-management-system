import { JobMapper } from '../mappers/job.mapper';

describe('JobMapper salary', () => {
  it('preserves zero and null salary fields', () => {
    const base = { id: 'job', companyId: 'company', status: 'DRAFT', version: 0 };
    const zero = JobMapper.toJobSummaryDto({ ...base, salaryMin: 0, salaryMax: 0, currency: 'VND' }, 'Company', []);
    expect(zero).toMatchObject({ salaryMin: 0, salaryMax: 0, currency: 'VND' });
    const negotiable = JobMapper.toJobSummaryDto({ ...base, salaryMin: null, salaryMax: null }, 'Company', []);
    expect(negotiable).toMatchObject({ salaryMin: null, salaryMax: null });
  });
});
