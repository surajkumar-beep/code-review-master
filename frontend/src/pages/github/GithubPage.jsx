import { useState } from 'react';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { connectGithub, disconnectGithub, getGithubStatus, listAvailableRepos } from '../../api/github';
import Icon from '../../components/common/Icon';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';
import { initials } from '../../utils/format';

export default function GithubPage() {
  const queryClient = useQueryClient();
  const [token, setToken] = useState('');
  const [showToken, setShowToken] = useState(false);

  const status = useQuery({ queryKey: ['github-status'], queryFn: getGithubStatus });
  const repos = useQuery({
    queryKey: ['github-repos'],
    queryFn: listAvailableRepos,
    enabled: !!status.data?.connected,
  });

  const refreshAll = () => {
    queryClient.invalidateQueries({ queryKey: ['github-status'] });
    queryClient.invalidateQueries({ queryKey: ['github-repos'] });
  };

  const connect = useMutation({
    mutationFn: () => connectGithub(token.trim()),
    onSuccess: () => {
      setToken('');
      refreshAll();
    },
  });

  const disconnect = useMutation({ mutationFn: disconnectGithub, onSuccess: refreshAll });

  if (status.isLoading) return <SkeletonCard height={150} />;
  if (status.error) return <p className="error">{status.error.message}</p>;

  const connected = status.data.connected;
  const login = status.data.githubLogin;

  return (
    <div className="page-stack">
      <div className="page-head">
        <div>
          <p className="eyebrow">Integrations</p>
          <h1 className="page-title">GitHub</h1>
        </div>
      </div>

      {connected ? (
        <section className="panel">
          <div className="gh-identity">
            <div className="who">
              <span className="avatar-sm">{initials(login)}</span>
              <div>
                <p className="eyebrow" style={{ margin: 0 }}>Connected as</p>
                <a className="gh-login" href={`https://github.com/${login}`} target="_blank" rel="noreferrer">
                  {login}
                </a>
              </div>
            </div>
            <button className="btn ghost" onClick={() => disconnect.mutate()} disabled={disconnect.isPending}>
              {disconnect.isPending ? <span className="spinner" /> : 'Disconnect'}
            </button>
          </div>
          {disconnect.error && <p className="error">{disconnect.error.message}</p>}
        </section>
      ) : (
        <section className="panel">
          <div className="panel-head">
            <div>
              <h3>Connect your account</h3>
              <p className="panel-sub">Use a fine-grained personal access token with read-only access</p>
            </div>
          </div>
          <ol className="steps">
            <li>Create a fine-grained token on GitHub under Developer settings.</li>
            <li>Grant read-only access to Contents, Pull requests and Metadata.</li>
            <li>Paste the token below and connect.</li>
          </ol>
          <form
            className="form-stack"
            style={{ marginTop: '1rem' }}
            onSubmit={(e) => { e.preventDefault(); connect.mutate(); }}
          >
            <div className="token-field">
              <input
                type={showToken ? 'text' : 'password'}
                placeholder="github_pat_…"
                value={token}
                onChange={(e) => setToken(e.target.value)}
                required
              />
              <button type="button" className="field-action" onClick={() => setShowToken((v) => !v)}>
                {showToken ? 'Hide' : 'Show'}
              </button>
            </div>
            {connect.error && <p className="error">{connect.error.message}</p>}
            <div className="row end">
              <button className="btn" type="submit" disabled={connect.isPending || !token.trim()}>
                {connect.isPending ? <span className="spinner" /> : 'Connect'}
              </button>
            </div>
          </form>
        </section>
      )}

      {connected && (
        <section className="panel">
          <div className="panel-head">
            <div>
              <h3>Your repositories</h3>
              <p className="panel-sub">{repos.data?.length || 0} available to import</p>
            </div>
          </div>

          {repos.isLoading && <SkeletonLines rows={4} />}
          {repos.error && <p className="error">{repos.error.message}</p>}

          {repos.data?.length > 0 && (
            <div className="repo-list">
              {repos.data.map((r, i) => (
                <article key={r.id} className="repo-card" style={{ animationDelay: `${i * 0.04}s` }}>
                  <a className="repo-name" href={r.htmlUrl} target="_blank" rel="noreferrer">
                    {r.fullName}
                    <Icon name="external" size={14} />
                  </a>
                  <div className="repo-meta">
                    <span className="pill-sm">{r.privateRepo ? 'Private' : 'Public'}</span>
                    <span className="pill-sm">{r.defaultBranch || 'main'}</span>
                  </div>
                </article>
              ))}
            </div>
          )}

          {repos.data && !repos.data.length && (
            <EmptyState icon="github" title="No repositories found" text="Repositories from your GitHub account will appear here." />
          )}
        </section>
      )}
    </div>
  );
}