import { NavLink } from 'react-router-dom';
import Icon from '../common/Icon';
import { initials } from '../../utils/format';

export default function Sidebar({ links, onToggleCollapse, user, onLogout }) {
  return (
    <aside className="sidebar">
      <div className="sidebar-head">
        <div className="logo-mark">CM</div>
        <div className="logo-text">Code Master</div>
        <button type="button" className="collapse-btn" onClick={onToggleCollapse} aria-label="Toggle sidebar">
          <Icon name="chevronLeft" size={16} />
        </button>
      </div>

      <p className="nav-section-label">Workspace</p>
      <nav className="side-nav">
        {links.map((link) => (
          <NavLink
            key={link.to}
            to={link.to}
            end={link.end}
            className="side-link"
            data-label={link.label}
            title={link.label}
          >
            <Icon name={link.icon} size={19} />
            <span className="nav-label">{link.label}</span>
          </NavLink>
        ))}
      </nav>

      <div className="sidebar-foot">
        <div className="user-chip">
          <span className="avatar-sm">{initials(user?.fullName)}</span>
          <div className="user-meta">
            <strong>{user?.fullName}</strong>
            <span>{user?.globalRole}</span>
          </div>
        </div>
        <button type="button" className="side-link" data-label="Log out" onClick={onLogout}>
          <Icon name="logout" size={19} />
          <span className="nav-label">Log out</span>
        </button>
      </div>
    </aside>
  );
}