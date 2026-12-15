export function SkeletonLines({ rows = 3 }) {
  return (
    <div className="skeleton-stack">
      {Array.from({ length: rows }, (_, i) => (
        <span key={i} className="skeleton" style={{ width: `${92 - i * 14}%` }} />
      ))}
    </div>
  );
}

export function SkeletonCard({ height = 120 }) {
  return (
    <div className="card skeleton-card" style={{ height }}>
      <span className="skeleton" style={{ width: '40%' }} />
      <span className="skeleton" style={{ width: '70%' }} />
      <span className="skeleton" style={{ width: '55%' }} />
    </div>
  );
}