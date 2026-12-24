import React, { useState } from 'react';
import { Outlet, NavLink, Link } from 'react-router-dom';
import { useAuthContext } from '../../features/auth/context/auth-context';
import { toggleTheme, getTheme } from '../../lib/talento-effects';
import { useLanguage } from '../../lib/i18n';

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

export const AdminLayout: React.FC = () => {
  const { session, logout } = useAuthContext();
  const [currentTheme, setCurrentTheme] = useState<'light' | 'dark'>(() => getTheme());
  const { language, toggleLanguage, t } = useLanguage();

  const handleToggleTheme = () => {
    const next = toggleTheme();
    setCurrentTheme(next);
  };

  const initials = ((session?.fullName || 'A').trim().split(/\s+/).slice(-2).map((w) => w[0]).join('') || 'A').toUpperCase();

  return (
    <div className="admin-shell shell">
      {/* Sidebar */}
      <aside className="shell-side">
        <div className="shell-brand">
          <Link to="/" className="logo" style={{ fontSize: '21px' }} aria-label="Về trang chủ Talento">
            <span className="dots">
              <i style={{ background: 'var(--red)' }} />
              <i />
              <i />
              <i />
            </span>
            <span>Talento</span>
          </Link>
          <span className="shell-badge red">ADMIN</span>
        </div>

        <div className="side-label">{t('adminNav.systemAdmin')}</div>

        <nav className="shell-nav">
          <NavLink
            to="/admin/companies"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="3" width="18" height="18" rx="3" />
              <path d="M9 3v18M3 9h6M3 15h6" />
            </svg>
            <span className="t">{t('adminNav.companies')}</span>
          </NavLink>
          <NavLink
            to="/admin/users"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2" />
              <circle cx="9" cy="7" r="4" />
              <path d="M23 21v-2a4 4 0 0 0-3-3.87M16 3.13a4 4 0 0 1 0 7.75" />
            </svg>
            <span className="t">{t('adminNav.users')}</span>
          </NavLink>
          <NavLink
            to="/admin/jobs"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="7" width="18" height="13" rx="3" />
              <path d="M9 7V5.5A1.5 1.5 0 0 1 10.5 4h3A1.5 1.5 0 0 1 15 5.5V7M3 12h18" />
            </svg>
            <span className="t">{t('adminNav.jobs')}</span>
          </NavLink>
          <NavLink to="/admin/statistics" className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}>
            <span className="t">{t('recruiterNav.statistics')}</span>
          </NavLink>
          <NavLink
            to="/admin/audit"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z" />
              <polyline points="14 2 14 8 20 8" />
              <line x1="16" y1="13" x2="8" y2="13" />
              <line x1="16" y1="17" x2="8" y2="17" />
            </svg>
            <span className="t">{t('adminNav.audit')}</span>
          </NavLink>
          <NavLink
            to="/admin/events"
            className={({ isActive }) => `nv ${isActive ? 'on active' : ''}`}
          >
            <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <circle cx="12" cy="12" r="10" />
              <line x1="12" y1="8" x2="12" y2="12" />
              <line x1="12" y1="16" x2="12.01" y2="16" />
            </svg>
            <span className="t">{t('adminNav.events')}</span>
          </NavLink>
        </nav>

        {/* Footer in sidebar */}
        <div className="shell-side-foot">
          <div className="shell-user">
            <span className="av p3" style={{ width: '34px', height: '34px' }}>
              {initials}
            </span>
            <div style={{ minWidth: 0, flex: 1 }}>
              <div className="shell-user-name">{session?.fullName ?? 'Admin'}</div>
              <div className="shell-user-role">{t('adminNav.adminRole')}</div>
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
        {/* Admin Topbar */}
        <header className="shell-top">
          <div className="shell-crumb">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round">
              <rect x="3" y="5" width="18" height="16" rx="3" />
              <path d="M3 10h18M8 3v4M16 3v4" />
            </svg>
            <span>{todayLabel()}</span>
            <span style={{ color: 'var(--line2)' }}>/</span>
            <b>Talento Admin</b>
          </div>

          <div className="shell-top-actions">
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

            <div className="me">
              <span className="av p3">
                {initials}
              </span>
              <span style={{ fontWeight: 600, fontSize: '13px' }}>{t('adminNav.profile')}</span>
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
