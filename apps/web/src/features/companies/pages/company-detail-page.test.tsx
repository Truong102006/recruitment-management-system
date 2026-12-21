import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render as testingRender, screen, fireEvent, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import React from 'react';
import { CompanyDetailPage } from './company-detail-page';
import { companiesApi } from '../api/companies.api';
import { ApiException } from '../../../lib/http/api-client';
import * as CompanyContextModule from '../context/company-context';
import type { CompanyDto } from '@rms/contracts/public';

vi.mock('../api/companies.api');

function render(element: React.ReactElement) {
  const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
  return testingRender(<QueryClientProvider client={client}>{element}</QueryClientProvider>);
}

const mockCompany: CompanyDto = {
  id: 'c1111111-1111-1111-1111-111111111111',
  name: 'Acme Corp',
  taxCode: 'TAX-123456',
  address: '123 Wall Street',
  website: 'https://acme.com',
  description: 'Leading global tech solutions.',
  approvalStatus: 'APPROVED',
  rejectionReason: null,
  version: 2,
  createdAt: '2026-01-01T00:00:00Z',
  updatedAt: '2026-01-02T00:00:00Z',
};

describe('CompanyDetailPage (UI16)', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    vi.spyOn(CompanyContextModule, 'useCompanyContext').mockReturnValue({
      currentCompanyId: mockCompany.id,
      currentCompany: mockCompany,
      currentRole: 'OWNER',
      memberships: [{ company: mockCompany, role: 'OWNER' }],
      setMemberships: vi.fn(),
      switchCompany: vi.fn(),
    });
  });

  it('renders loading state initially', () => {
    vi.mocked(companiesApi.getCompany).mockReturnValue(new Promise(() => {}));
    render(<CompanyDetailPage />);
    expect(screen.getByTestId('ui16-company-loading')).toBeInTheDocument();
  });

  it('offers company creation when there is no membership', async () => {
    vi.spyOn(CompanyContextModule, 'useCompanyContext').mockReturnValue({
      currentCompanyId: null,
      currentCompany: null,
      currentRole: null,
      memberships: [],
      setMemberships: vi.fn(),
      switchCompany: vi.fn(),
    });

    render(<CompanyDetailPage />);
    await waitFor(() => {
      expect(screen.getByTestId('company-create-form')).toBeInTheDocument();
    });
  });

  it('creates a company and refreshes memberships', async () => {
    vi.mocked(companiesApi.getCompany).mockResolvedValue(mockCompany);
    vi.mocked(companiesApi.createCompany).mockResolvedValue({
      ...mockCompany,
      approvalStatus: 'PENDING',
    });
    render(<CompanyDetailPage />);
    await screen.findByTestId('company-edit-form');
    fireEvent.click(screen.getByRole('button', { name: 'Tạo doanh nghiệp' }));
    fireEvent.change(screen.getByLabelText('Tên doanh nghiệp'), {
      target: { value: 'New Company' },
    });
    fireEvent.change(screen.getByLabelText('Mã số thuế'), { target: { value: 'TAX-12345' } });
    fireEvent.change(screen.getByLabelText('Địa chỉ trụ sở'), {
      target: { value: '123 Main Street' },
    });
    fireEvent.submit(screen.getByTestId('company-create-form'));
    await waitFor(() =>
      expect(companiesApi.createCompany).toHaveBeenCalledWith({
        name: 'New Company',
        taxCode: 'TAX-12345',
        address: '123 Main Street',
      }),
    );
    expect(await screen.findByTestId('success-alert')).toHaveTextContent('chờ duyệt');
  });

  it('loads and populates company information successfully', async () => {
    vi.mocked(companiesApi.getCompany).mockResolvedValue(mockCompany);

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('company-name-input')).toHaveValue('Acme Corp');
    });

    expect(screen.getByTestId('company-tax-code-input')).toHaveValue('TAX-123456');
    expect(screen.getByTestId('company-address-input')).toHaveValue('123 Wall Street');
    expect(screen.getByTestId('company-website-input')).toHaveValue('https://acme.com');
    expect(screen.getByTestId('company-description-input')).toHaveValue(
      'Leading global tech solutions.',
    );
    expect(screen.getByText('Đã duyệt')).toBeInTheDocument();
  });

  it('FE26: displays warning banner when company status is PENDING (BR02)', async () => {
    const pendingCompany: CompanyDto = {
      ...mockCompany,
      approvalStatus: 'PENDING',
    };
    vi.mocked(companiesApi.getCompany).mockResolvedValue(pendingCompany);

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('approval-status-pending-alert')).toBeInTheDocument();
    });
    expect(screen.getByText(/Doanh nghiệp hiện đang ở trạng thái/i)).toBeInTheDocument();
  });

  it('displays rejection banner when company status is REJECTED', async () => {
    const rejectedCompany: CompanyDto = {
      ...mockCompany,
      approvalStatus: 'REJECTED',
      rejectionReason: 'Thiếu giấy phép kinh doanh hợp lệ.',
    };
    vi.mocked(companiesApi.getCompany).mockResolvedValue(rejectedCompany);

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('approval-status-rejected-alert')).toBeInTheDocument();
    });
    expect(screen.getByText(/Thiếu giấy phép kinh doanh hợp lệ/i)).toBeInTheDocument();
  });

  it('validates required fields before submitting', async () => {
    vi.mocked(companiesApi.getCompany).mockResolvedValue(mockCompany);

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('company-name-input')).toHaveValue('Acme Corp');
    });

    fireEvent.change(screen.getByTestId('company-name-input'), { target: { value: '   ' } });
    fireEvent.change(screen.getByTestId('company-address-input'), { target: { value: '' } });
    fireEvent.click(screen.getByTestId('save-company-btn'));

    expect(screen.getByTestId('error-name')).toHaveTextContent(
      'Tên doanh nghiệp không được để trống',
    );
    expect(screen.getByTestId('error-address')).toHaveTextContent('Địa chỉ không được để trống');
    expect(companiesApi.updateCompany).not.toHaveBeenCalled();
  });

  it('submits updated company details and shows success alert', async () => {
    vi.mocked(companiesApi.getCompany).mockResolvedValue(mockCompany);
    const updatedCompany: CompanyDto = {
      ...mockCompany,
      name: 'Acme International',
      version: 3,
    };
    vi.mocked(companiesApi.updateCompany).mockResolvedValue(updatedCompany);

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('company-name-input')).toHaveValue('Acme Corp');
    });

    fireEvent.change(screen.getByTestId('company-name-input'), {
      target: { value: 'Acme International' },
    });
    fireEvent.click(screen.getByTestId('save-company-btn'));

    await waitFor(() => {
      expect(companiesApi.updateCompany).toHaveBeenCalledWith(mockCompany.id, {
        name: 'Acme International',
        address: '123 Wall Street',
        website: 'https://acme.com',
        description: 'Leading global tech solutions.',
        version: 2,
      });
    });

    expect(screen.getByTestId('success-alert')).toBeInTheDocument();
  });

  it('FE29 & BR01: handles 409 Conflict by preserving user input and offering reload', async () => {
    vi.mocked(companiesApi.getCompany).mockResolvedValue(mockCompany);
    vi.mocked(companiesApi.updateCompany).mockRejectedValue(
      new ApiException(409, { code: 'VERSION_MISMATCH', message: 'Conflict' }),
    );

    render(<CompanyDetailPage />);

    await waitFor(() => {
      expect(screen.getByTestId('company-name-input')).toHaveValue('Acme Corp');
    });

    fireEvent.change(screen.getByTestId('company-name-input'), {
      target: { value: 'New Name Edited by User' },
    });
    fireEvent.click(screen.getByTestId('save-company-btn'));

    await waitFor(() => {
      expect(screen.getByTestId('conflict-alert')).toBeInTheDocument();
    });

    // Form retains user edited value!
    expect(screen.getByTestId('company-name-input')).toHaveValue('New Name Edited by User');

    // Clicking reload reloads data
    const newerCompany: CompanyDto = {
      ...mockCompany,
      name: 'Name From Server',
      version: 3,
    };
    vi.mocked(companiesApi.getCompany).mockResolvedValue(newerCompany);

    fireEvent.click(screen.getByTestId('reload-latest-btn'));

    await waitFor(() => {
      expect(screen.getByTestId('company-name-input')).toHaveValue('Name From Server');
    });
  });
});
