import { useQueries, useQuery } from '@tanstack/react-query';
import { useSearchParams } from 'react-router-dom';
import { listProjects } from '../../api/projects';
import { listProjectReviews } from '../../api/reviews';
import ReviewCard from '../../components/reviews/ReviewCard';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonCard } from '../../components/common/Skeleton';

const STATUSES = ['OPEN', 'CHANGES_REQUESTED', 'REJECTED', 'APPROVED', 'MERGED', 'CLOSED'];

export default function ReviewsPage() {
  const [params, setParams] = useSearchParams();
  const status = params.get('status') || '';

  const projects = useQuery({ queryKey: ['projects'], queryFn: listProjects });
  const list = projects.data?.content || [];

  const queries = useQueries({
    queries: list.map((p) => ({
      queryKey: ['project-reviews', String(p.id), ''],
      queryFn: () => listProjectReviews(p.id),
    })),
  });

  const loading = projects.isLoading || queries.some((q) => q.isLoading);
  const rows = queries
    .flatMap((q, i) => (q.data || []).map((r) => ({ ...r, projectName: list[i].name })))
    .filter((r) => !status || r.status === status);

  const setStatus = (value) => setParams(value ? { status: value } : {});

  return (
    <div className="page-stack">
      <div className="page-head">
        <div>
          <p className="eyebrow">Code review</p>
          <h1 className="page-title">Reviews</h1>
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

      {projects.error && <p className="error">{projects.error.message}</p>}

      {loading && (
        <div className="review-cards">
          {[0, 1, 2].map((i) => <SkeletonCard key={i} height={180} />)}
        </div>
      )}

      {!loading && rows.length > 0 && (
        <div className="review-cards">
          {rows.map((r, i) => (
            <ReviewCard key={r.id} review={r} projectName={r.projectName} index={i} />
          ))}
        </div>
      )}

      {!loading && !rows.length && (
        <section className="panel">
          <EmptyState icon="reviews" title="No reviews found" text="Reviews from your projects will appear here." />
        </section>
      )}
    </div>
  );
}