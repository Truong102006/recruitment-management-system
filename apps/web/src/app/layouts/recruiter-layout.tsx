import React, { useState } from 'react';
import { Outlet, NavLink, useNavigate, Link } from 'react-router-dom';
import { useCompanyContext } from '../../features/companies/context/company-context';
import { useAuthContext } from '../../features/auth/context/auth-context';
import { toggleTheme, getTheme } from '../../lib/talento-effects';
import { useLanguage } from '../../lib/i18n';

const NAV_ICONS = {
  overview: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="3" width="7" height="9" rx="2" />
      <rect x="14" y="3" width="7" height="5" rx="2" />
      <rect x="14" y="12" width="7" height="9" rx="2" />
      <rect x="3" y="16" width="7" height="5" rx="2" />
    </svg>
  ),
  jobs: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="7" width="18" height="13" rx="3" />
      <path d="M9 7V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V7M3 12h18" />
    </svg>
  ),
  applications: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <circle cx="9" cy="8" r="3.2" />
      <path d="M3 20c0-3.3 2.7-6 6-6s6 2.7 6 6M16 5.2a3.2 3.2 0 010 6M18 14.3c1.8.8 3 2.6 3 4.7" />
    </svg>
  ),
  interviews: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <rect x="3" y="5" width="18" height="16" rx="3" />
      <path d="M3 10h18M8 3v4M16 3v4" />
    </svg>
  ),
  company: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M4 21V8l8-5 8 5v13" />
      <path d="M9 21v-6h6v6M9 11h.01M15 11h.01" />
    </svg>
  ),
  statistics: (
    <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
      <path d="M18 20V10M12 20V4M6 20v-6" />
    </svg>
  ),
};

function todayLabel() {
  try {
    const text = new Date().toLocaleDateString('vi-VN', {
      weekday: 'long',
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
    });
    return text.charAt(0).toUpperCase() + text.slice(1);
  } catch {
    return '';
  }
}

export const RecruiterLayout: React.FC = () => {
  const navigate = useNavigate();
  const { currentCompany, currentRole, memberships, switchCompany } = useCompanyContext();
  const { session, logout } = useAuthContext();
  const [currentTheme, setCurrentTheme] = useState<'light' | 'dark'>(() => getTheme());
  const { language, toggleLanguage, t } = useLanguage();
  const [userMenuOpen, setUserMenuOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');

  const handleToggleTheme = () => {
    const next = toggleTheme();
    setCurrentTheme(next);
  };

  const initials = ((session?.fullName || session?.email || 'R').trim().split(/\s+/).slice(-2).map((w) => w[0]).join('') || 'R').toUpperCase();

  return (
    <div
      className="recruiter-shell shell"
    >
      {/* Sidebar */}
      <aside className="shell-side">
        <div className="shell-brand">
          <Link to="/" className="logo" style={{ fontSize: '21px' }} aria-label="Về trang chủ Talento">
            <span className="dots">
              <i />
              <i />
              <i />
              <i />
            </span>
            <span>Talento</span>
          </Link>
          <span className="shell-badge">RECRUITER</span>
        </div>

        {/* Create new button */}
        <button
          type="button"
          className="side-create"
          onClick={() => navigate('/recruiter/jobs/new')}
        >
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round">
            <path d="M12 5v14M5 12h14" />
          </svg>
          {t('recruiterNav.postJob')}
        </button>

        <div className="side-label">{t('common.all').toUpperCase()}</div>

        <nav className="shell-nav">
          <NavLink
            to="/recruiter"
            end
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.overview}
            <span className="t">{t('recruiterNav.overview')}</span>
          </NavLink>
          <NavLink
            to="/recruiter/jobs"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.jobs}
            <span className="t">{t('recruiterNav.jobs')}</span>
          </NavLink>
          <NavLink
            to="/recruiter/applications"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.applications}
            <span className="t">{t('recruiterNav.applications')}</span>
          </NavLink>
          <NavLink
            to="/interviews"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.interviews}
            <span className="t">{t('recruiterNav.interviews')}</span>
          </NavLink>
          <NavLink
            to="/recruiter/members"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.company}
            <span className="t">{t('recruiterNav.company')}</span>
          </NavLink>
          <NavLink
            to="/recruiter/statistics"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            {NAV_ICONS.statistics}
            <span className="t">{t('recruiterNav.statistics')}</span>
          </NavLink>
        </nav>

        {/* Company Switcher */}
        {memberships.length > 0 && (
          <div style={{ marginTop: '4px' }}>
            <div className="side-label" style={{ padding: '4px 8px 6px' }}>
              DOANH NGHIỆP
            </div>
            <select
              id="company-select"
              aria-label="Chọn doanh nghiệp"
              className="shell-select"
              value={currentCompany?.id ?? ''}
              onChange={(e) => switchCompany(e.target.value)}
            >
              {memberships.map((m) => (
                <option key={m.company.id} value={m.company.id}>
                  {m.company.name} ({m.role})
                </option>
              ))}
            </select>
          </div>
        )}

        {/* Footer in sidebar */}
        <div className="shell-side-foot">
          <div className="shell-user">
            <span className="av p1" style={{ width: '34px', height: '34px' }}>
              {initials}
            </span>
            <div style={{ minWidth: 0, flex: 1 }}>
              <div className="shell-user-name">{session?.fullName ?? 'Recruiter'}</div>
              <div className="shell-user-role">{currentRole ?? 'Member'}</div>
            </div>
          </div>
          <button
            type="button"
            onClick={() => void logout()}
            className="shell-logout"
          >
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round" strokeLinejoin="round">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9" />
            </svg>
            {t('nav.logout')}
          </button>
        </div>
      </aside>

      {/* Main Content Area */}
      <div className="shell-body">
        {/* Recruiter Topbar */}
        <header className="shell-top">
          <div className="shell-crumb">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="5" width="18" height="16" rx="3" />
              <path d="M3 10h18M8 3v4M16 3v4" />
            </svg>
            <span>{todayLabel()}</span>
            <span style={{ color: 'var(--line2)' }}>/</span>
            <b>{currentCompany?.name ?? 'Talento Workspace'}</b>
          </div>

          <div className="shell-top-actions">
            <label className="search shell-search" style={{ width: '230px' }}>
              <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.9" strokeLinecap="round">
                <circle cx="11" cy="11" r="6.5" />
                <path d="M20 20l-4.2-4.2" />
              </svg>
              <input
                type="search"
                placeholder={t('nav.quickSearch')}
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
              />
            </label>

            {/* Lang button */}
            <button
              type="button"
              className="lang"
              onClick={toggleLanguage}
              aria-label={t('nav.switchLanguage')}
            >
              <span className={language === 'vi' ? 'on' : ''}>VI</span>
              <span className={language === 'en' ? 'on' : ''}>EN</span>
            </button>

            {/* Theme button */}
            <button
              type="button"
              className="thm"
              onClick={handleToggleTheme}
              aria-label={t('nav.toggleTheme')}
            >
              {currentTheme === 'dark' ? (
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                  <circle cx="12" cy="12" r="4" />
                  <path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
                </svg>
              ) : (
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M20 14.5A8 8 0 019.5 4a8 8 0 1010.5 10.5z" />
                </svg>
              )}
            </button>

            {/* User profile with menu */}
            <div className="me-wrap">
              <button
                type="button"
                className="me"
                onClick={() => setUserMenuOpen((prev) => !prev)}
                aria-label="Tài khoản cá nhân"
              >
                <span className="av p1">
                  {initials}
                </span>
                <span style={{ fontWeight: 600 }}>Tài khoản</span>
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
                  <path d="M6 9l6 6 6-6" />
                </svg>
              </button>

              {userMenuOpen && (
                <div className="menu" role="menu">
                  <div className="who">
                    <b>{session?.fullName ?? 'Recruiter'}</b>
                    <span>{session?.email}</span>
                  </div>
                  <button type="button" onClick={() => navigate('/recruiter/members')}>
                    Hồ sơ doanh nghiệp
                  </button>
                  <button
                    type="button"
                    className="out"
                    onClick={() => {
                      setUserMenuOpen(false);
                      void logout();
                    }}
                  >
                    Đăng xuất
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        {/* Content body */}
        <main className="shell-main">
          <Outlet />
        </main>
      </div>
    </div>
  );
};
