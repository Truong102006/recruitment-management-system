import React, { useState } from 'react';
import { Link, NavLink, Outlet, useNavigate } from 'react-router-dom';
import { useAuth } from '../../features/auth/context/auth-context';
import { toggleTheme, getTheme } from '../../lib/talento-effects';
import { useLanguage } from '../../lib/i18n';

const CANDIDATE_NAV = [
  { to: '/jobs', key: 'candidateNav.jobs' },
  { to: '/candidate/applications', key: 'candidateNav.applications' },
  { to: '/candidate/profile', key: 'candidateNav.profile' },
  { to: '/candidate/cvs', key: 'candidateNav.cvs' },
  { to: '/candidate/saved-jobs', key: 'candidateNav.savedJobs' },
  { to: '/notifications', key: 'candidateNav.notifications' },
] as const;

export function CandidateLayout() {
  const { actor, logout } = useAuth();
  const navigate = useNavigate();
  const [currentTheme, setCurrentTheme] = useState<'light' | 'dark'>(() => getTheme());
  const { language, toggleLanguage, t } = useLanguage();

  const handleLogout = async () => {
    await logout();
    navigate('/login');
  };

  const handleToggleTheme = () => {
    const next = toggleTheme();
    setCurrentTheme(next);
  };

  const initials = ((actor?.fullName || actor?.email || 'U').trim().split(/\s+/).slice(-2).map((w) => w[0]).join('') || 'U').toUpperCase();

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh', background: 'var(--canvas-grad)', backgroundAttachment: 'fixed' }}>
      <a href="#candidate-main" className="skip-link">
        {t('nav.skipToContent')}
      </a>

      {/* Top Header */}
      <header
        style={{
          backgroundColor: 'var(--glass-strong)',
          backdropFilter: 'var(--glass-blur)',
          WebkitBackdropFilter: 'var(--glass-blur)',
          borderBottom: '1px solid var(--glass-border)',
          position: 'sticky',
          top: 0,
          zIndex: 100,
          boxShadow: '0 10px 30px rgba(47, 84, 180, 0.08)',
        }}
      >
        <div
          className="container"
          style={{
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'space-between',
            height: '72px',
            gap: '16px',
          }}
        >
          <div style={{ display: 'flex', alignItems: 'center', gap: '12px' }}>
            <Link to="/" className="logo" aria-label="Về trang chủ Talento">
              <span className="dots">
                <i />
                <i />
                <i />
                <i />
              </span>
              <span>Talento</span>
            </Link>
            <span className="shell-badge">CANDIDATE</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            {/* Lang toggle */}
            <button
              type="button"
              className="lang"
              onClick={toggleLanguage}
              aria-label={t('nav.switchLanguage')}
            >
              <span className={language === 'vi' ? 'on' : ''}>VI</span>
              <span className={language === 'en' ? 'on' : ''}>EN</span>
            </button>

            {/* Theme toggle */}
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
              <span className="av p0">
                {initials}
              </span>
              <span
                style={{
                  fontSize: '13.5px',
                  fontWeight: 600,
                  color: 'var(--ink)',
                  maxWidth: '160px',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap',
                }}
              >
                {actor?.fullName || actor?.email}
              </span>
            </div>

            <button
              type="button"
              className="btn sm danger"
              onClick={() => void handleLogout()}
            >
              {t('nav.logout')}
            </button>
          </div>
        </div>
      </header>

      {/* Sub-nav for candidate */}
      <div style={{ padding: '14px 0 0' }}>
        <div className="container">
          <div
            style={{
              display: 'flex',
              gap: '6px',
              overflowX: 'auto',
              whiteSpace: 'nowrap',
              padding: '6px',
              background: 'var(--glass-strong)',
              backdropFilter: 'var(--glass-blur)',
              WebkitBackdropFilter: 'var(--glass-blur)',
              border: '1px solid var(--glass-border)',
              borderRadius: '999px',
              boxShadow: 'var(--glass-sh)',
            }}
          >
            {CANDIDATE_NAV.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                className={({ isActive }) => `nv ${isActive ? 'on' : ''}`}
                style={{ width: 'auto', padding: '8px 16px', borderRadius: '999px', fontSize: '13.5px', boxShadow: 'none' }}
              >
                {t(item.key)}
              </NavLink>
            ))}
          </div>
        </div>
      </div>

      {/* Main Content */}
      <main id="candidate-main" style={{ flex: 1, padding: '20px 0 28px' }}>
        <div className="container">
          <Outlet />
        </div>
      </main>

      {/* Footer */}
      <footer
        style={{
          backgroundColor: 'var(--card)',
          padding: '20px 0',
          color: 'var(--muted)',
          fontSize: '13px',
          textAlign: 'center',
          borderTop: '1px solid var(--hair)',
        }}
      >
        <div className="container">{t('candidateNav.footer')}</div>
      </footer>
    </div>
  );
}
