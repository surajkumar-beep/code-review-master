import { Link } from 'react-router-dom';
import Icon from '../common/Icon';
import StatusBadge from '../common/StatusBadge';

export default function ReviewCard({ review, projectName, index = 0 }) {
  return (
    <article className="review-card" style={{ animationDelay: `${index * 0.06}s` }}>
      <div className="review-top">
        <h3 className="review-name">{review.title}</h3>
        <StatusBadge status={review.status} />
      </div>
      <div className="review-project">
        <div>
          <span className="eyebrow">Project Name</span>
          <p>{projectName}</p>
        </div>
        <Link to={`/reviews/${review.id}`} className="view-more">
          View more <Icon name="arrowRight" size={15} />
        </Link>
      </div>
      <div className="review-foot">
        <span className="muted small">
          #{review.pullNumber} · {review.sourceBranch} → {review.targetBranch}
        </span>
      </div>
    </article>
  );
}