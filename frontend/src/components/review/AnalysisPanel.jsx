import { useMutation, useQueryClient } from '@tanstack/react-query';
import { runAi, runRules } from '../../api/reviews';
import Icon from '../common/Icon';
import EmptyState from '../common/EmptyState';

export default function AnalysisPanel({ reviewId, findings }) {
  const queryClient = useQueryClient();

  const run = useMutation({
    mutationFn: (kind) => (kind === 'ai' ? runAi(reviewId) : runRules(reviewId)),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['analysis', String(reviewId)] }),
  });

  const counts = findings.reduce((acc, f) => {
    acc[f.severity] = (acc[f.severity] || 0) + 1;
    return acc;
  }, {});

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Code analysis</h3>
          <p className="panel-sub">Rule scan checks added lines for quality and security issues</p>
        </div>
        <div className="row">
          <button className="btn ghost" onClick={() => run.mutate('rules')} disabled={run.isPending}>
            <Icon name="search" size={15} /> Run rule scan
          </button>
          <button className="btn" onClick={() => run.mutate('ai')} disabled={run.isPending}>
            AI review
          </button>
        </div>
      </div>

      {run.isPending && <p className="muted small">Analysing the pull request…</p>}
      {run.error && <p className="error">{run.error.message}</p>}

      {findings.length > 0 && (
        <div className="stat-chips">
          <span className="stat-chip"><b>{findings.length}</b> total</span>
          {['ERROR', 'WARNING', 'INFO'].map((s) => counts[s] ? (
            <span key={s} className="stat-chip"><b>{counts[s]}</b> {s.toLowerCase()}</span>
          ) : null)}
        </div>
      )}

      <ul className="list-plain">
        {findings.map((f, i) => (
          <li key={f.id} className="finding" style={{ animationDelay: `${i * 0.04}s` }}>
            <div className="finding-head">
              <span className={`sev sev-${f.severity.toLowerCase()}`}>{f.severity}</span>
              <span>{f.category}</span>
              {f.filePath && <span>· {f.filePath}:{f.line}</span>}
              <span>· {f.source === 'AI' ? 'AI review' : 'Rule scan'}</span>
            </div>
            <p>{f.message}</p>
          </li>
        ))}
      </ul>
      {!findings.length && <EmptyState icon="search" title="No analysis yet" text="Run a rule scan or an AI review to see findings here." />}
    </section>
  );
}