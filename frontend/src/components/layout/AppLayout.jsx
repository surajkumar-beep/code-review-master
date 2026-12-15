import { NavLink, Outlet } from 'react-router-dom';
import { useTheme } from '../../context/ThemeContext';

const links = [
  { to: '/', label: 'Dashboard' },
  { to: '/projects', label: 'Projects' },
  { to: '/reviews', label: 'Reviews' },
  { to: '/notifications', label: 'Notifications' },
  { to: '/profile', label: 'Profile' },
];

export default function AppLayout() {
  const { theme, toggleTheme } = useTheme();

  return (
    <>
      <header className="app-header">
        <strong>Code Review</strong>
        <nav className="nav-links">
          {links.map((link) => (
            <NavLink key={link.to} to={link.to} end={link.to === '/'}>
              {link.label}
            </NavLink>
          ))}
        </nav>
        <button className="button secondary" onClick={toggleTheme}>
          {theme === 'light' ? 'Dark mode' : 'Light mode'}
        </button>
      </header>
      <main className="app-main">
        <Outlet />
      </main>
    </>
  );
}