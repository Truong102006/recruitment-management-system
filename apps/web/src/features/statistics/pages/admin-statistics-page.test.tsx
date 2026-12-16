import React from 'react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { statisticsApi } from '../api/statistics.api';
import { AdminStatisticsPage } from './admin-statistics-page';

afterEach(() => vi.restoreAllMocks());

describe('UI25 AdminStatisticsPage', () => {
  it('loads aggregate system statistics without companyId and renders null rates as dash', async () => {
    const getFunnel = vi.spyOn(statisticsApi, 'getRecruitmentFunnel').mockResolvedValue({
      submitted: 0,
      screening: 0,
      interviewed: 0,
      hired: 0,
      rejected: 0,
      publishedJobs: 4,
      stages: [
        { status: 'SCREENING', count: 0, rate: null },
        { status: 'INTERVIEWED', count: 0, rate: null },
        { status: 'HIRED', count: 0, rate: null },
        { status: 'REJECTED', count: 0, rate: null },
      ],
      asOf: '2026-12-16T10:00:00Z',
      rates: { overallHiredRate: null },
    });

    render(<AdminStatisticsPage />);

    await waitFor(() =>
      expect(screen.getByTestId('admin-statistics-html-table')).toBeInTheDocument(),
    );
    expect(getFunnel).toHaveBeenCalledWith(
      undefined,
      expect.objectContaining({ from: expect.any(String), to: expect.any(String) }),
      expect.any(AbortSignal),
    );
    expect(screen.getByTestId('admin-count-submitted')).toHaveTextContent('0');
    expect(screen.getByTestId('admin-overall-hired-rate')).toHaveTextContent('—');
  });

  it('rejects custom date ranges longer than 366 days', async () => {
    const getFunnel = vi.spyOn(statisticsApi, 'getRecruitmentFunnel').mockResolvedValue({
      submitted: 10,
      screening: 5,
      interviewed: 3,
      hired: 2,
      rejected: 1,
      publishedJobs: 2,
      stages: [{ status: 'HIRED', count: 2, rate: 20 }],
      asOf: '2026-12-16T10:00:00Z',
      rates: { overallHiredRate: 20 },
    });

    render(<AdminStatisticsPage />);
    await waitFor(() =>
      expect(screen.getByTestId('admin-statistics-html-table')).toBeInTheDocument(),
    );

    fireEvent.click(screen.getByTestId('admin-toggle-custom-range-btn'));
    fireEvent.change(screen.getByTestId('admin-custom-start-date-input'), {
      target: { value: '2025-01-01' },
    });
    fireEvent.change(screen.getByTestId('admin-custom-end-date-input'), {
      target: { value: '2026-01-03' },
    });
    fireEvent.click(screen.getByTestId('admin-apply-custom-range-btn'));

    expect(screen.getByTestId('admin-date-range-error-alert')).toHaveTextContent('366 ngày');
    expect(getFunnel).toHaveBeenCalledTimes(1);
  });
});
