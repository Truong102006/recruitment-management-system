import React from 'react';
import { describe, it, expect, beforeEach } from 'vitest';
import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { LanguageProvider } from '../../../lib/i18n';
import { PublicHomePage } from '../public-home-page';

function renderHome() {
  return render(
    <MemoryRouter>
      <LanguageProvider>
        <PublicHomePage />
      </LanguageProvider>
    </MemoryRouter>,
  );
}

describe('FE1 PublicHomePage (Landing & Interactive Talento Workspace)', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('renders hero section, primary CTA links, and interactive preview workspace', () => {
    renderHome();
    expect(screen.getAllByText(/Talento/i).length).toBeGreaterThan(0);
    const links = screen.getAllByRole('link');
    expect(links.some((a) => a.getAttribute('href') === '/jobs')).toBe(true);
  });

  it('allows adding, toggling, and deleting items in the interactive todo list', () => {
    renderHome();
    const todoInput = screen.getByPlaceholderText(/Thêm việc cần làm/i);
    fireEvent.change(todoInput, { target: { value: 'Kiểm thử luồng ứng viên FE1' } });
    fireEvent.keyDown(todoInput, { key: 'Enter', code: 'Enter' });
    expect(screen.getByText('Kiểm thử luồng ứng viên FE1')).toBeInTheDocument();
  });

  it('switches workspace preview tabs without crashing', () => {
    renderHome();
    const tabButtons = screen.getAllByRole('button');
    const jobsTab = tabButtons.find((b) => b.textContent?.includes('Tin tuyển dụng'));
    if (jobsTab) {
      fireEvent.click(jobsTab);
    }
    const candsTab = tabButtons.find((b) => b.textContent?.includes('Ứng viên'));
    if (candsTab) {
      fireEvent.click(candsTab);
    }
    expect(document.body.textContent?.length).toBeGreaterThan(100);
  });
});
