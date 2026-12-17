import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { getDashboard, getMetrics } from '../../api/dashboard';
import { useAuth } from '../../context/AuthContext';
import Icon from '../../components/common/Icon';
import KpiCard from '../../components/common/KpiCard';
import EmptyState from '../../components/common/EmptyState';
import StatusBadge from '../../components/common/StatusBadge';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';

function greeting() {
  const hour = new Date().getHours();
  if (hour < 12) return 'Good morning';
  if (hour < 17) return 'Good afternoon';
  return 'Good evening';
}

function formatHours(hours) {
  if (hours == null) return null;
  if (hours < 1) return `${Math.round(hours * 60)} min`;
  return `${hours.toFixed(1)} h`;
}

export default function DashboardPage() {
  const { user } = useAuth();
  const dashboard = useQuery({ queryKey: ['dashboard'], queryFn: getDashboard });
  const metrics = useQuery({ queryKey: ['dashboard-metrics'], queryFn: getMetrics });

  const data = dashboard.data;
  const m = metrics.data;
  const firstName = user?.fullName?.split(' ')[0] || 'there';

  return (
    <div className="page-stack dashboard">
      <div className="page-head">
        <div>
          <p className="eyebrow">{greeting()}</p>
          <h1 className="page-title">Welcome back, {firstName}</h1>
        </div>
        <Link to="/reviews" className="btn ghost">
          Open reviews <Icon name="arrowRight" size={16} />
        </Link>
      </div>

      {dashboard.error && <p className="error">{dashboard.error.message}</p>}

      {dashboard.isLoading && (
        <>
          <div className="kpi-grid">
            {[0, 1, 2, 3].map((i) => <SkeletonCard key={i} height={118} />)}
          </div>
          <div className="panel">
            <SkeletonLines rows={4} />
          </div>
        </>
      )}

      {data && (
        <>
          <div className="kpi-grid">
            <KpiCard
              index={0}
              icon="reviews"
              label="Open pull requests"
              value={data.openReviewsCreatedByMe}
              hint="Reviews you created that are still open"
            />
            <KpiCard
              index={1}
              icon="inbox"
              label="Pending reviews"
              value={data.pendingReviews}
              hint="Waiting for your decision"
            />
            <KpiCard
              index={2}
              icon="clock"
              label="Avg review time"
              value={formatHours(m?.avgReviewHours) ?? '—'}
              hint={m?.reviewsTimed
                ? `Across ${m.reviewsTimed} completed review(s)`
                : 'Appears after the first decision'}
            />
            <KpiCard
              index={3}
              icon="gauge"
              label="Code quality score"
              value={m?.codeQualityScore ?? '—'}
              suffix={m?.codeQualityScore != null ? '/100' : ''}
              hint={m?.reviewsAnalysed
                ? `From ${m.reviewsAnalysed} analysed review(s)`
                : 'Run an analysis on a review to see this'}
            />
          </div>

          <section className="panel">
            <div className="panel-head">
              <div>
                <h3>Waiting for my decision</h3>
                <p className="panel-sub">Reviews that need your response</p>
              </div>
              <span className="pill-sm">{data.myPendingReviews.length} item(s)</span>
            </div>

            {data.myPendingReviews.length ? (
              <div className="table-wrap">
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Review</th>
                      <th>Project</th>
                      <th>Repository</th>
                      <th>Status</th>
                      <th className="right">Action</th>
                    </tr>
                  </thead>
                  <tbody>
                    {data.myPendingReviews.map((r, i) => (
                      <tr key={r.id} style={{ animationDelay: `${i * 0.06}s` }}>
                        <td className="strong">{r.title}</td>
                        <td>{r.projectName}</td>
                        <td className="muted">{r.repositoryName}</td>
                        <td><StatusBadge status={r.status} /></td>
                        <td className="right">
                          <Link className="view-link" to={`/reviews/${r.id}`}>
                            View <Icon name="arrowRight" size={14} />
                          </Link>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            ) : (
              <EmptyState
                icon="reviews"
                title="All caught up"
                text="No reviews are waiting for your decision right now."
              />
            )}
          </section>
        </>
      )}
    </div>
  );
}