import { useEffect, useState } from 'react';
import { Outlet, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { useTheme } from '../../context/ThemeContext';
import Sidebar from './Sidebar';
import Icon from '../common/Icon';
import NotificationBell from '../notifications/NotificationBell';
import { initials } from '../../utils/format';

const LINKS = [
  { to: '/', label: 'Dashboard', icon: 'dashboard', end: true },
  { to: '/projects', label: 'Projects', icon: 'projects' },
  { to: '/reviews', label: 'Reviews', icon: 'reviews' },
  { to: '/github', label: 'GitHub', icon: 'github' },
  { to: '/profile', label: 'Profile', icon: 'profile' },
];

const ADMIN_LINK = { to: '/admin', label: 'Admin', icon: 'admin' };

function pageTitle(path) {
  const all = [...LINKS, ADMIN_LINK];
  const exact = all.find((l) => l.to === path);
  if (exact) return exact.label;
  const nested = all.find((l) => l.to !== '/' && path.startsWith(l.to));
  return nested ? nested.label : '';
}

export default function AppLayout() {
  const { theme, toggleTheme } = useTheme();
  const { user, signOut } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [collapsed, setCollapsed] = useState(() => localStorage.getItem('cm_sidebar') === 'collapsed');
  const [drawerOpen, setDrawerOpen] = useState(false);
  const links = user?.globalRole === 'ADMIN' ? [...LINKS, ADMIN_LINK] : LINKS;

  useEffect(() => {
    localStorage.setItem('cm_sidebar', collapsed ? 'collapsed' : 'open');
  }, [collapsed]);

  useEffect(() => {
    setDrawerOpen(false);
  }, [location.pathname]);

  const logout = () => {
    signOut();
    navigate('/login');
  };

  return (
    <div className={`shell ${collapsed ? 'is-collapsed' : ''} ${drawerOpen ? 'drawer-open' : ''}`}>
      <Sidebar
        links={links}
        onToggleCollapse={() => setCollapsed((c) => !c)}
        user={user}
        onLogout={logout}
      />
      <div className="drawer-backdrop" onClick={() => setDrawerOpen(false)} />

      <div className="shell-main">
        <header className="topbar">
          <div className="topbar-left">
            <button type="button" className="icon-btn menu-btn" onClick={() => setDrawerOpen(true)} aria-label="Open menu">
              <Icon name="menu" size={18} />
            </button>
            <span className="topbar-title">{pageTitle(location.pathname)}</span>
          </div>
          <div className="topbar-right">
            <NotificationBell />
            <button type="button" className="icon-btn" onClick={toggleTheme} aria-label="Switch theme">
              <Icon name={theme === 'light' ? 'moon' : 'sun'} size={17} />
            </button>
            <span className="user-pill">
              <span className="avatar-sm">{initials(user?.fullName)}</span>
              <span className="user-name">{user?.fullName}</span>
            </span>
          </div>
        </header>

        <main className="app-main">
          <div key={location.pathname} className="page-enter">
            <Outlet />
          </div>
        </main>
      </div>
    </div>
  );
}