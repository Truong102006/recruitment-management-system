import React, { useState, useEffect, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { interviewsApi } from '../api/interviews.api';
import { ApiException } from '../../../lib/http/api-client';
import type { InterviewItem } from '../api/interviews.api';
import { EvaluationScorecard } from '../../evaluations/evaluation-scorecard';

export const InterviewEvaluationPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();

  const [interview, setInterview] = useState<InterviewItem | null>(null);
  const [loading, setLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);

  const loadInterview = useCallback(async () => {
    if (!id) return;
    setLoading(true);
    setError(null);
    try {
      const data = await interviewsApi.getInterviewDetail(id);
      setInterview(data);
    } catch (err: unknown) {
      if (err instanceof ApiException) {
        setError(err.message || 'Không thể tải thông tin buổi phỏng vấn');
      } else {
        setError('Đã có lỗi xảy ra');
      }
    } finally {
      setLoading(false);
    }
  }, [id]);

  useEffect(() => {
    void loadInterview();
  }, [loadInterview]);

  if (loading) {
    return (
      <div
        className="interview-evaluation-page"
        data-testid="ui22-interview-evaluation"
        style={{ padding: '2rem' }}
      >
        <p>Đang tải thông tin buổi phỏng vấn...</p>
      </div>
    );
  }

  if (!interview) {
    return (
      <div
        className="interview-evaluation-page"
        data-testid="ui22-interview-evaluation"
        style={{ padding: '2rem' }}
      >
        <h2>Phiếu Đánh giá Phỏng vấn</h2>
        {error ? (
          <div
            data-testid="error-alert"
            style={{
              padding: '0.85rem 1.25rem',
              background: 'var(--color-danger-subtle)',
              border: '1px solid var(--color-danger)',
              borderRadius: '8px',
              marginBottom: '1rem',
              color: 'var(--color-danger)',
            }}
          >
            {error}
          </div>
        ) : (
          <p>Không tìm thấy buổi phỏng vấn yêu cầu.</p>
        )}
        <button
          type="button"
          onClick={() => navigate('/interviews')}
          style={{ padding: '0.5rem 1rem', cursor: 'pointer' }}
        >
          ← Quay lại Lịch phỏng vấn
        </button>
      </div>
    );
  }

  return (
    <div
      className="interview-evaluation-page"
      data-testid="ui22-interview-evaluation"
      style={{ maxWidth: '850px', margin: '0 auto', padding: '1.5rem' }}
    >
      <div style={{ marginBottom: '1.5rem' }}>
        <button
          type="button"
          onClick={() => navigate('/interviews')}
          style={{
            background: 'none',
            border: 'none',
            color: 'var(--color-primary)',
            cursor: 'pointer',
            padding: 0,
            marginBottom: '0.5rem',
            fontWeight: 600,
          }}
        >
          ← Quay lại lịch phỏng vấn
        </button>
        <h1 style={{ fontSize: '1.75rem', fontWeight: 700, margin: '0 0 0.25rem' }}>
          Phiếu Đánh giá Phỏng vấn (UI22)
        </h1>
        <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>
          Ứng viên: <strong>{interview.candidateName}</strong> • Vị trí:{' '}
          <strong>{interview.jobTitle}</strong>
          {interview.interviewers.length > 0 && (
            <span>
              {' '}
              • Người đánh giá: <strong>{interview.interviewers[0]?.fullName}</strong>
            </span>
          )}
        </p>
      </div>

      {/* BR13 Confidentiality Notice */}
      <div
        style={{
          background: '#f8fafc',
          border: '1px solid #cbd5e1',
          borderRadius: '8px',
          padding: '1rem',
          marginBottom: '1.5rem',
          fontSize: '0.85rem',
          color: '#475569',
        }}
      >
        🔒 <strong>Bảo mật nghiệp vụ (BR13):</strong> Điểm số, khuyến nghị tuyển dụng và nhận xét
        này là <strong>tuyệt mật nội bộ doanh nghiệp</strong>. Ứng viên không bao giờ nhìn thấy hoặc
        nhận được thông tin này qua bất kỳ giao diện, email hay thông báo nào.
      </div>

      <div
        className="card"
        data-testid="evaluation-scorecard-card"
        style={{ padding: '1.5rem' }}
      >
        <EvaluationScorecard interviewId={interview.id} />
      </div>
    </div>
  );
};
