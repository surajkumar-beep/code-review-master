import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { disconnectGithub, getGithubStatus, listAvailableRepos, startGithubOAuth } from '../../api/github';
import Icon from '../../components/common/Icon';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';
import { initials } from '../../utils/format';

export default function GithubPage() {
  const queryClient = useQueryClient();
  const [params, setParams] = useSearchParams();
  const [success, setSuccess] = useState('');
  const [failure, setFailure] = useState('');
  const [starting, setStarting] = useState(false);

  const status = useQuery({ queryKey: ['github-status'], queryFn: getGithubStatus });
  const repos = useQuery({
    queryKey: ['github-repos'],
    queryFn: listAvailableRepos,
    enabled: !!status.data?.connected,
  });

  useEffect(() => {
    if (params.get('connected')) {
      setSuccess('GitHub connected successfully.');
      queryClient.invalidateQueries({ queryKey: ['github-status'] });
      queryClient.invalidateQueries({ queryKey: ['github-repos'] });
      setParams({}, { replace: true });
    } else if (params.get('error')) {
      setFailure(params.get('error'));
      setParams({}, { replace: true });
    }
  }, []);

  const disconnect = useMutation({
    mutationFn: disconnectGithub,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['github-status'] });
      queryClient.invalidateQueries({ queryKey: ['github-repos'] });
    },
  });

  const connect = async () => {
    setFailure('');
    setSuccess('');
    setStarting(true);
    try {
      await startGithubOAuth();
    } catch (err) {
      setFailure(err.message);
      setStarting(false);
    }
  };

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

      {success && <p className="ok-note">{success}</p>}
      {failure && <p className="error">{failure}</p>}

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
        </section>
      ) : (
        <section className="panel">
          <div className="panel-head">
            <div>
              <h3>Connect your account</h3>
              <p className="panel-sub">Sign in with GitHub and approve access.</p>
            </div>
          </div>
          <div className="row end">
            <button className="btn" onClick={connect} disabled={starting}>
              {starting ? <span className="spinner" /> : <><Icon name="external" size={15} /> Connect with GitHub</>}
            </button>
          </div>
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