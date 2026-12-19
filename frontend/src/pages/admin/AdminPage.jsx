import { useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  adminAudit, adminChangeRole, adminChangeStatus, adminDeleteProject, adminProjects,
  adminResetPassword, adminStats, adminUsers,
} from '../../api/admin';
import { api } from '../../api/client';
import KpiCard from '../../components/common/KpiCard';
import Modal from '../../components/common/Modal';
import Icon from '../../components/common/Icon';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';
import { dateTime, initials } from '../../utils/format';

const TABS = [['overview', 'Overview'], ['users', 'Users'], ['projects', 'Projects'], ['audit', 'Audit log']];

export default function AdminPage() {
  const [params, setParams] = useSearchParams();
  const tab = params.get('tab') || 'overview';
  const go = (next) => setParams(next === 'overview' ? {} : { tab: next });

  return (
    <div className="page-stack">
      <div className="page-head">
        <div>
          <p className="eyebrow">Administration</p>
          <h1 className="page-title">Admin</h1>
        </div>
      </div>

      <nav className="tabs">
        {TABS.map(([key, label]) => (
          <button key={key} className={`tab ${tab === key ? 'active' : ''}`} onClick={() => go(key)}>
            {label}
          </button>
        ))}
      </nav>

      {tab === 'overview' && <OverviewTab go={go} />}
      {tab === 'users' && <UsersTab />}
      {tab === 'projects' && <ProjectsTab />}
      {tab === 'audit' && <AuditTab />}
    </div>
  );
}

function Pager({ page, totalPages, onChange }) {
  return (
    <div className="pager">
      <button className="btn ghost sm" disabled={page === 0} onClick={() => onChange(page - 1)}>Previous</button>
      <span className="muted small">Page {page + 1} of {Math.max(totalPages, 1)}</span>
      <button className="btn ghost sm" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>Next</button>
    </div>
  );
}

function OverviewTab({ go }) {
  const { data, isLoading, error } = useQuery({ queryKey: ['admin-stats'], queryFn: adminStats });

  if (isLoading) {
    return (
      <div className="kpi-grid">
        {[0, 1, 2, 3, 4].map((i) => <SkeletonCard key={i} height={118} />)}
      </div>
    );
  }
  if (error) return <p className="error">{error.message}</p>;

  const cards = [
    { label: 'Users', value: data.totalUsers, icon: 'users', hint: 'Open user management', onClick: () => go('users') },
    { label: 'Disabled users', value: data.disabledUsers, icon: 'shield', hint: 'Review disabled accounts', onClick: () => go('users') },
    { label: 'Projects', value: data.totalProjects, icon: 'projects', hint: 'Open the project list', onClick: () => go('projects') },
    { label: 'Reviews', value: data.totalReviews, icon: 'reviews', hint: 'Open all reviews', to: '/reviews' },
    { label: 'Open reviews', value: data.openReviews, icon: 'clock', hint: 'Reviews awaiting action', to: '/reviews?status=OPEN' },
  ];

  return (
    <div className="kpi-grid">
      {cards.map((c, i) => {
        const card = <KpiCard index={i} icon={c.icon} label={c.label} value={c.value} hint={c.hint} />;
        return c.to ? (
          <Link key={c.label} to={c.to} className="kpi-link">{card}</Link>
        ) : (
          <button key={c.label} type="button" className="kpi-link" onClick={c.onClick}>{card}</button>
        );
      })}
    </div>
  );
}

function UsersTab() {
  const queryClient = useQueryClient();
  const [input, setInput] = useState('');
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [resetFor, setResetFor] = useState(null);
  const [password, setPassword] = useState('');

  const { data, isLoading, error } = useQuery({
    queryKey: ['admin-users', search, page],
    queryFn: () => adminUsers(search, page),
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['admin-users'] });

  const role = useMutation({
    mutationFn: ({ id, globalRole }) => adminChangeRole(id, globalRole),
    onSuccess: refresh,
  });

  const status = useMutation({
    mutationFn: ({ id, enabled }) => adminChangeStatus(id, enabled),
    onSuccess: refresh,
  });

  const reset = useMutation({
    mutationFn: () => adminResetPassword(resetFor.id, password),
    onSuccess: () => {
      setResetFor(null);
      setPassword('');
    },
  });

  const failure = role.error || status.error;

  return (
    <div className="page-stack">
      <section className="panel">
        <form
          className="search-bar"
          onSubmit={(e) => {
            e.preventDefault();
            setPage(0);
            setSearch(input.trim());
          }}
        >
          <input placeholder="Search by name or email" value={input} onChange={(e) => setInput(e.target.value)} />
          <button className="btn" type="submit"><Icon name="search" size={15} /> Search</button>
        </form>

        {failure && <p className="error">{failure.message}</p>}
        {isLoading && <SkeletonLines rows={5} />}
        {error && <p className="error">{error.message}</p>}

        {data && data.content.length > 0 && (
          <div className="table-wrap">
            <table className="data-table">
              <thead>
                <tr>
                  <th>User</th>
                  <th>Role</th>
                  <th>Access</th>
                  <th className="right">Password</th>
                </tr>
              </thead>
              <tbody>
                {data.content.map((u, i) => (
                  <tr key={u.id} style={{ animationDelay: `${i * 0.04}s` }}>
                    <td>
                      <div className="user-cell">
                        <span className="avatar-sm">{initials(u.fullName)}</span>
                        <div>
                          <strong>{u.fullName}</strong>
                          <small>{u.email}</small>
                        </div>
                      </div>
                    </td>
                    <td>
                      <select
                        className="role-select"
                        value={u.globalRole}
                        onChange={(e) => role.mutate({ id: u.id, globalRole: e.target.value })}
                      >
                        <option value="USER">User</option>
                        <option value="ADMIN">Admin</option>
                      </select>
                    </td>
                    <td>
                      <div className="table-actions">
                        <button className="btn sm ghost" onClick={() => status.mutate({ id: u.id, enabled: true })}>Enable</button>
                        <button className="btn sm danger" onClick={() => status.mutate({ id: u.id, enabled: false })}>Disable</button>
                      </div>
                    </td>
                    <td className="right">
                      <button className="btn sm ghost" onClick={() => setResetFor(u)}>Reset</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {data && !data.content.length && <EmptyState icon="users" title="No users found" />}
        {data && <Pager page={data.page} totalPages={data.totalPages} onChange={setPage} />}
      </section>

      <Modal open={!!resetFor} onClose={() => setResetFor(null)} title="Reset password">
        <p className="muted">Set a new password for <strong>{resetFor?.email}</strong>.</p>
        <label className="field" style={{ marginTop: '1rem' }}>
          <span className="field-label">New password (8+ characters)</span>
          <input type="password" minLength={8} maxLength={72} value={password} onChange={(e) => setPassword(e.target.value)} />
        </label>
        {reset.error && <p className="error">{reset.error.message}</p>}
        <div className="row end modal-actions">
          <button className="btn ghost" onClick={() => setResetFor(null)}>Cancel</button>
          <button className="btn" disabled={password.length < 8 || reset.isPending} onClick={() => reset.mutate()}>
            {reset.isPending ? <span className="spinner" /> : 'Save password'}
          </button>
        </div>
      </Modal>
    </div>
  );
}

function ProjectsTab() {
  const queryClient = useQueryClient();
  const [target, setTarget] = useState(null);
  const { data, isLoading, error } = useQuery({ queryKey: ['admin-projects'], queryFn: adminProjects });
  const users = useQuery({
    queryKey: ['admin-all-users'],
    queryFn: () => api.get('/api/admin/users?page=0&size=100'),
  });

  const ownerOf = (id) => users.data?.content.find((u) => u.id === id);

  const del = useMutation({
    mutationFn: () => adminDeleteProject(target.id),
    onSuccess: () => {
      setTarget(null);
      queryClient.invalidateQueries({ queryKey: ['admin-projects'] });
    },
  });

  return (
    <section className="panel">
      {isLoading && <SkeletonLines rows={5} />}
      {error && <p className="error">{error.message}</p>}

      {data && data.content.length > 0 && (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>Project</th>
                <th>Owner</th>
                <th>Created</th>
                <th className="right">Action</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((p, i) => {
                const owner = ownerOf(p.ownerId);
                return (
                  <tr key={p.id} style={{ animationDelay: `${i * 0.04}s` }}>
                    <td className="strong">{p.name}</td>
                    <td>
                      <div className="user-cell">
                        <span className="avatar-sm">{initials(owner?.fullName || '?')}</span>
                        <div>
                          <strong>{owner?.fullName || `User #${p.ownerId}`}</strong>
                          {owner && <small>{owner.email}</small>}
                        </div>
                      </div>
                    </td>
                    <td className="muted">{dateTime(p.createdAt)}</td>
                    <td className="right">
                      <button className="btn sm danger" onClick={() => setTarget(p)}>Delete</button>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      )}

      {data && !data.content.length && <EmptyState icon="projects" title="No projects yet" />}

      <Modal open={!!target} onClose={() => setTarget(null)} title="Delete project?">
        <p className="alert-text">“{target?.name}” and everything inside it will be permanently removed.</p>
        {del.error && <p className="error">{del.error.message}</p>}
        <div className="row end modal-actions">
          <button className="btn ghost" onClick={() => setTarget(null)}>Cancel</button>
          <button className="btn" onClick={() => del.mutate()} disabled={del.isPending}>
            {del.isPending ? <span className="spinner" /> : 'Delete'}
          </button>
        </div>
      </Modal>
    </section>
  );
}

function AuditTab() {
  const [page, setPage] = useState(0);
  const { data, isLoading, error } = useQuery({
    queryKey: ['admin-audit', page],
    queryFn: () => adminAudit(page),
  });

  return (
    <section className="panel">
      {isLoading && <SkeletonLines rows={6} />}
      {error && <p className="error">{error.message}</p>}

      {data && data.content.length > 0 && (
        <div className="table-wrap">
          <table className="data-table">
            <thead>
              <tr>
                <th>When</th>
                <th>Admin</th>
                <th>Action</th>
                <th>Target</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((a, i) => (
                <tr key={a.id} style={{ animationDelay: `${i * 0.03}s` }}>
                  <td className="muted">{dateTime(a.at)}</td>
                  <td>{a.actorName}</td>
                  <td className="strong">{a.action}</td>
                  <td>{a.target}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {data && !data.content.length && <EmptyState icon="clock" title="No admin actions yet" />}
      {data && <Pager page={data.page} totalPages={data.totalPages} onChange={setPage} />}
    </section>
  );
}