import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import {
  changeMemberRole, deleteProject, getProject, getProjectStats, importRepo, listMembers,
  listProjectRepos, removeMember, removeRepo, updateProject,
} from '../../api/projects';
import { listAvailableRepos } from '../../api/github';
import { createReview, listProjectReviews } from '../../api/reviews';
import { useAuth } from '../../context/AuthContext';
import ProjectCharts from '../../components/analytics/ProjectCharts';
import AddMemberModal from '../../components/projects/AddMemberModal';
import ReviewCard from '../../components/reviews/ReviewCard';
import Modal from '../../components/common/Modal';
import Icon from '../../components/common/Icon';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';
import { dateTime, initials } from '../../utils/format';
import ErrorNotice from '../../components/common/ErrorNotice';

const ROLE_LABEL = { PROJECT_MANAGER: 'Manager', DEVELOPER: 'Developer', REVIEWER: 'Reviewer' };
const TABS = [['overview', 'Overview'], ['members', 'Members'], ['repos', 'Repositories'], ['reviews', 'Reviews'], ['stats', 'Stats']];
const STATUSES = ['OPEN', 'CHANGES_REQUESTED', 'REJECTED', 'APPROVED', 'MERGED', 'CLOSED'];

export default function ProjectDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [tab, setTab] = useState('overview');
  const project = useQuery({ queryKey: ['project', id], queryFn: () => getProject(id) });
  const members = useQuery({ queryKey: ['members', id], queryFn: () => listMembers(id) });

  if (project.isLoading) return <SkeletonCard height={200} />;
  if (project.error) return <p className="error">{project.error.message}</p>;

  const memberList = members.data || [];
  const myRole = memberList.find((m) => m.userId === user.id)?.projectRole;
  const isManager = user.globalRole === 'ADMIN' || myRole === 'PROJECT_MANAGER';
  const roleText = myRole ? ROLE_LABEL[myRole] : user.globalRole === 'ADMIN' ? 'Admin' : 'Not a member';

  return (
    <div className="page-stack">
      <section className="panel project-hero">
        <div>
          <p className="eyebrow">Project</p>
          <h1>{project.data.name}</h1>
          <p className="muted">{project.data.description || 'No description added yet.'}</p>
        </div>
        <span className="role-chip solid">
          <span className="dot" /> Your role: <strong>{roleText}</strong>
        </span>
      </section>

      <nav className="tabs">
        {TABS.map(([key, label]) => (
          <button key={key} className={`tab ${tab === key ? 'active' : ''}`} onClick={() => setTab(key)}>
            {label}
          </button>
        ))}
      </nav>

      {tab === 'overview' && <OverviewTab project={project.data} isManager={isManager} />}
      {tab === 'members' && <MembersTab projectId={id} members={memberList} isManager={isManager} />}
      {tab === 'repos' && <ReposTab projectId={id} isManager={isManager} />}
      {tab === 'reviews' && <ReviewsTab projectId={id} projectName={project.data.name} />}
      {tab === 'stats' && <StatsTab projectId={id} />}
    </div>
  );
}

function OverviewTab({ project, isManager }) {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  const [name, setName] = useState(project.name);
  const [description, setDescription] = useState(project.description || '');
  const [confirming, setConfirming] = useState(false);

  const save = useMutation({
    mutationFn: () => updateProject(project.id, { name: name.trim(), description: description.trim() || null }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['project', String(project.id)] });
      queryClient.invalidateQueries({ queryKey: ['projects'] });
    },
  });

  const remove = useMutation({
    mutationFn: () => deleteProject(project.id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      navigate('/projects');
    },
  });

  if (!isManager) {
    return (
      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>About this project</h3>
            <p className="panel-sub">Created {dateTime(project.createdAt)}</p>
          </div>
        </div>
        <p className="readable">{project.description || 'No description added yet.'}</p>
      </section>
    );
  }

  return (
    <div className="page-stack">
      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Project details</h3>
            <p className="panel-sub">Visible to every member</p>
          </div>
        </div>
        <form className="form-stack" onSubmit={(e) => { e.preventDefault(); save.mutate(); }}>
          <label className="field">
            <span className="field-label">Name</span>
            <input value={name} onChange={(e) => setName(e.target.value)} maxLength={100} required />
          </label>
          <label className="field">
            <span className="field-label">Description</span>
            <textarea rows={3} value={description} onChange={(e) => setDescription(e.target.value)} maxLength={500} />
          </label>
          {save.error && <p className="error">{save.error.message}</p>}
          {save.isSuccess && !save.isPending && <p className="ok-note">Changes saved.</p>}
          <div className="row end">
            <button className="btn" type="submit" disabled={save.isPending}>
              {save.isPending ? <span className="spinner" /> : 'Save changes'}
            </button>
          </div>
        </form>
      </section>

      <section className="panel danger-zone">
        <div className="row between">
          <div>
            <h3>Delete project</h3>
            <p className="panel-sub">Removes the project, its members and reviews. This cannot be undone.</p>
          </div>
          <button className="btn danger" onClick={() => setConfirming(true)}>
            <Icon name="trash" size={15} /> Delete project
          </button>
        </div>
      </section>

      <Modal open={confirming} onClose={() => setConfirming(false)} title="Delete this project?">
        <p className="alert-text">“{project.name}” and everything inside it will be permanently removed.</p>
        {remove.error && <p className="error">{remove.error.message}</p>}
        <div className="row end modal-actions">
          <button className="btn ghost" onClick={() => setConfirming(false)}>Cancel</button>
          <button className="btn" onClick={() => remove.mutate()} disabled={remove.isPending}>
            {remove.isPending ? <span className="spinner" /> : 'Delete'}
          </button>
        </div>
      </Modal>
    </div>
  );
}

function MembersTab({ projectId, members, isManager }) {
  const queryClient = useQueryClient();
  const [adding, setAdding] = useState(false);
  const refresh = () => queryClient.invalidateQueries({ queryKey: ['members', projectId] });

  const change = useMutation({
    mutationFn: ({ userId, role }) => changeMemberRole(projectId, userId, role),
    onSuccess: refresh,
  });

  const remove = useMutation({
    mutationFn: (userId) => removeMember(projectId, userId),
    onSuccess: refresh,
  });

  const error = change.error || remove.error;

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Members</h3>
          <p className="panel-sub">{members.length} people in this project</p>
        </div>
        {isManager && (
          <button className="btn" onClick={() => setAdding(true)}>
            <Icon name="plus" size={16} /> Add member
          </button>
        )}
      </div>

      {error && <p className="error">{error.message}</p>}

      <div className="member-list">
        {members.map((m, i) => (
          <div key={m.userId} className="member-row" style={{ animationDelay: `${i * 0.05}s` }}>
            <span className="avatar-sm">{initials(m.fullName)}</span>
            <div className="member-id">
              <strong>{m.fullName}</strong>
              <small>{m.email}</small>
            </div>
            {isManager ? (
              <select
                className="role-select"
                value={m.projectRole}
                onChange={(e) => change.mutate({ userId: m.userId, role: e.target.value })}
              >
                {Object.entries(ROLE_LABEL).map(([value, label]) => (
                  <option key={value} value={value}>{label}</option>
                ))}
              </select>
            ) : (
              <span className="role-pill">{ROLE_LABEL[m.projectRole]}</span>
            )}
            {isManager ? (
              <button className="icon-btn sm" onClick={() => remove.mutate(m.userId)} aria-label="Remove member">
                <Icon name="trash" size={14} />
              </button>
            ) : <span />}
          </div>
        ))}
        {!members.length && <EmptyState icon="users" title="No members yet" />}
      </div>

      <AddMemberModal
        open={adding}
        onClose={() => setAdding(false)}
        projectId={projectId}
        existingIds={members.map((m) => m.userId)}
      />
    </section>
  );
}

function ReposTab({ projectId, isManager }) {
  const queryClient = useQueryClient();
  const [choice, setChoice] = useState('');

  const repos = useQuery({ queryKey: ['repos', projectId], queryFn: () => listProjectRepos(projectId) });
  const available = useQuery({
    queryKey: ['github-repos'],
    queryFn: listAvailableRepos,
    enabled: isManager,
    retry: false,
  });

  const refresh = () => queryClient.invalidateQueries({ queryKey: ['repos', projectId] });

  const importMutation = useMutation({
    mutationFn: () => importRepo(projectId, choice),
    onSuccess: () => {
      setChoice('');
      refresh();
    },
  });

  const removeMutation = useMutation({
    mutationFn: (repoId) => removeRepo(projectId, repoId),
    onSuccess: refresh,
  });

  const imported = new Set((repos.data || []).map((r) => r.fullName));
  const options = (available.data || []).filter((r) => !imported.has(r.fullName));
  const error = importMutation.error || removeMutation.error;

  return (
    <div className="page-stack">
      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Repositories</h3>
            <p className="panel-sub">{repos.data?.length || 0} connected to this project</p>
          </div>
        </div>

        {repos.isLoading && <SkeletonLines rows={3} />}

        {repos.data?.length > 0 && (
          <div className="repo-list">
            {repos.data.map((r) => (
              <article key={r.id} className="repo-card">
                <a className="repo-name" href={r.htmlUrl} target="_blank" rel="noreferrer">
                  {r.fullName}
                  <Icon name="external" size={14} />
                </a>
                <div className="repo-meta">
                  <span className="pill-sm">{r.privateRepo ? 'Private' : 'Public'}</span>
                  <span className="pill-sm">{r.defaultBranch || 'main'}</span>
                </div>
                {isManager && (
                  <div className="repo-actions">
                    <button className="btn sm ghost" onClick={() => removeMutation.mutate(r.id)}>
                      <Icon name="trash" size={13} /> Remove
                    </button>
                  </div>
                )}
              </article>
            ))}
          </div>
        )}

        {repos.data && !repos.data.length && (
          <EmptyState icon="projects" title="No repository yet" text="Import a GitHub repository to start reviewing its pull requests." />
        )}
      </section>

      {isManager && (
        <section className="panel">
          <div className="panel-head">
            <div>
              <h3>Import a repository</h3>
              <p className="panel-sub">From your connected GitHub account</p>
            </div>
          </div>

          {available.error ? (
            <div className="empty-inline">
              <p className="muted">{available.error.message}</p>
              <Link to="/github" className="btn sm">Connect GitHub</Link>
            </div>
          ) : available.isLoading ? (
            <SkeletonLines rows={2} />
          ) : options.length === 0 ? (
            <p className="muted">
              No repositories available to import. Every repository from your GitHub account is already in this project, or the account has none.
            </p>
          ) : (
            <form className="repo-form" onSubmit={(e) => { e.preventDefault(); importMutation.mutate(); }}>
              <select value={choice} onChange={(e) => setChoice(e.target.value)} required>
                <option value="">Choose a repository</option>
                {options.map((r) => <option key={r.id} value={r.fullName}>{r.fullName}</option>)}
              </select>
              <button className="btn" type="submit" disabled={!choice || importMutation.isPending}>
                {importMutation.isPending ? <span className="spinner" /> : <><Icon name="plus" size={15} /> Import</>}
              </button>
            </form>
          )}
          {error && <p className="error">{error.message}</p>}
        </section>
      )}
    </div>
  );
}

function ReviewsTab({ projectId, projectName }) {
  const queryClient = useQueryClient();
  const [status, setStatus] = useState('');
  const [repoId, setRepoId] = useState('');
  const [pr, setPr] = useState('');

  const reviews = useQuery({
    queryKey: ['project-reviews', projectId, status],
    queryFn: () => listProjectReviews(projectId, status),
  });
  const repos = useQuery({ queryKey: ['repos', projectId], queryFn: () => listProjectRepos(projectId) });

  const create = useMutation({
    mutationFn: () => createReview(repoId, Number(pr)),
    onSuccess: () => {
      setPr('');
      queryClient.invalidateQueries({ queryKey: ['project-reviews', projectId] });
    },
  });

  return (
    <div className="page-stack">
      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Reviews</h3>
            <p className="panel-sub">Pull requests under review in this project</p>
          </div>
        </div>

        <div className="filter-pills">
          <button className={`pill-btn ${!status ? 'active' : ''}`} onClick={() => setStatus('')}>All</button>
          {STATUSES.map((s) => (
            <button key={s} className={`pill-btn ${status === s ? 'active' : ''}`} onClick={() => setStatus(s)}>
              {s.replace('_', ' ')}
            </button>
          ))}
        </div>

        <div className="review-cards" style={{ marginTop: '1rem' }}>
          {reviews.isLoading && [0, 1].map((i) => <SkeletonCard key={i} height={170} />)}
          {reviews.data?.map((r, i) => (
            <ReviewCard key={r.id} review={r} projectName={projectName} index={i} />
          ))}
        </div>

        {reviews.data && !reviews.data.length && (
          <EmptyState icon="reviews" title="No reviews here" text="Start a review from a pull request below." />
        )}
      </section>

      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Start a review</h3>
            <p className="panel-sub">Choose a repository and enter its pull request number</p>
          </div>
        </div>
        <form className="review-form" onSubmit={(e) => { e.preventDefault(); create.mutate(); }}>
          <select value={repoId} onChange={(e) => setRepoId(e.target.value)} required>
            <option value="">Choose a repository</option>
            {repos.data?.map((r) => <option key={r.id} value={r.id}>{r.fullName}</option>)}
          </select>
          <input type="number" min={1} placeholder="Pull request number" value={pr} onChange={(e) => setPr(e.target.value)} required />
          <button className="btn" type="submit" disabled={create.isPending || !repoId || !pr}>
            {create.isPending ? <span className="spinner" /> : 'Create review'}
          </button>
        </form>
        <ErrorNotice error={create.error} />
      </section>
    </div>
  );
}

function StatsTab({ projectId }) {
  const stats = useQuery({ queryKey: ['stats', projectId], queryFn: () => getProjectStats(projectId) });
  if (stats.isLoading) return <SkeletonLines rows={6} />;
  if (stats.error) return <p className="error">{stats.error.message}</p>;
  return <ProjectCharts stats={stats.data} />;
}