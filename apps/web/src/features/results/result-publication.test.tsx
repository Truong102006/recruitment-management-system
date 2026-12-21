import React from 'react';
import { afterEach, describe, expect, it, vi } from 'vitest';
import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { apiClient, ApiException } from '../../lib/http/api-client';
import { ResultPublication } from './result-publication';

afterEach(() => vi.restoreAllMocks());

describe('UI23 ResultPublication', () => {
  it('previews and publishes HIRED result with an Idempotency-Key', async () => {
    const onPublished = vi.fn();
    const post = vi
      .spyOn(apiClient, 'post')
      .mockResolvedValueOnce({ publicMessage: 'Chúc mừng bạn trúng tuyển!' })
      .mockResolvedValueOnce({
        applicationId: 'app-1',
        status: 'HIRED',
        version: 4,
        resultPublishedAt: '2026-12-16T10:00:00Z',
      });

    render(<ResultPublication applicationId="app-1" version={3} onPublished={onPublished} />);

    fireEvent.change(screen.getByLabelText('Thông điệp công khai'), {
      target: { value: 'Chúc mừng bạn trúng tuyển!' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Xem trước kết quả' }));

    await waitFor(() =>
      expect(screen.getByLabelText('Nội dung ứng viên sẽ nhận')).toHaveTextContent(
        'Chúc mừng bạn trúng tuyển!',
      ),
    );
    expect(post).toHaveBeenNthCalledWith(1, '/applications/app-1/result/preview', {
      version: 3,
      result: 'HIRED',
      publicMessage: 'Chúc mừng bạn trúng tuyển!',
    });

    fireEvent.click(screen.getByRole('button', { name: 'Công bố kết quả' }));

    await waitFor(() =>
      expect(screen.getByRole('status')).toHaveTextContent('Đã công bố kết quả.'),
    );
    expect(post).toHaveBeenNthCalledWith(
      2,
      '/applications/app-1/result',
      {
        version: 3,
        result: 'HIRED',
        publicMessage: 'Chúc mừng bạn trúng tuyển!',
      },
      { idempotencyKey: expect.any(String) },
    );
    expect(onPublished).toHaveBeenCalledWith({
      applicationId: 'app-1',
      status: 'HIRED',
      version: 4,
      resultPublishedAt: '2026-12-16T10:00:00Z',
    });
  });

  it('requires and forwards internalReason when REJECTED is selected', async () => {
    const onPublished = vi.fn();
    const post = vi
      .spyOn(apiClient, 'post')
      .mockResolvedValueOnce({ publicMessage: 'Cảm ơn bạn đã ứng tuyển.' })
      .mockResolvedValueOnce({
        applicationId: 'app-2',
        status: 'REJECTED',
        version: 5,
        resultPublishedAt: '2026-12-16T10:05:00Z',
      });

    render(<ResultPublication applicationId="app-2" version={4} onPublished={onPublished} />);

    fireEvent.change(screen.getByLabelText('Kết quả'), { target: { value: 'REJECTED' } });
    fireEvent.change(screen.getByLabelText('Thông điệp công khai'), {
      target: { value: 'Cảm ơn bạn đã ứng tuyển.' },
    });
    fireEvent.change(screen.getByLabelText('Lý do nội bộ'), {
      target: { value: 'Chưa đạt yêu cầu hệ thống phân tán.' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Xem trước kết quả' }));

    await waitFor(() =>
      expect(screen.getByLabelText('Nội dung ứng viên sẽ nhận')).toBeInTheDocument(),
    );

    fireEvent.click(screen.getByRole('button', { name: 'Công bố kết quả' }));
    await waitFor(() => expect(onPublished).toHaveBeenCalledTimes(1));

    expect(post).toHaveBeenNthCalledWith(
      2,
      '/applications/app-2/result',
      {
        version: 4,
        result: 'REJECTED',
        publicMessage: 'Cảm ơn bạn đã ứng tuyển.',
        internalReason: 'Chưa đạt yêu cầu hệ thống phân tán.',
      },
      { idempotencyKey: expect.any(String) },
    );
  });

  it('invalidates preview on form edit and renders ApiException alerts', async () => {
    vi.spyOn(apiClient, 'post')
      .mockResolvedValueOnce({ publicMessage: 'Preview ban đầu' })
      .mockRejectedValueOnce(new ApiException(409, { message: 'Hồ sơ chưa hoàn tất phỏng vấn.' }));

    render(<ResultPublication applicationId="app-3" version={2} onPublished={vi.fn()} />);

    fireEvent.change(screen.getByLabelText('Thông điệp công khai'), {
      target: { value: 'Preview ban đầu' },
    });
    fireEvent.click(screen.getByRole('button', { name: 'Xem trước kết quả' }));
    await waitFor(() =>
      expect(screen.getByLabelText('Nội dung ứng viên sẽ nhận')).toBeInTheDocument(),
    );

    fireEvent.change(screen.getByLabelText('Thông điệp công khai'), {
      target: { value: 'Nội dung đã chỉnh' },
    });
    expect(screen.queryByLabelText('Nội dung ứng viên sẽ nhận')).not.toBeInTheDocument();

    fireEvent.click(screen.getByRole('button', { name: 'Xem trước kết quả' }));
    await waitFor(() =>
      expect(screen.getByRole('alert')).toHaveTextContent('Hồ sơ chưa hoàn tất phỏng vấn.'),
    );
  });
});
