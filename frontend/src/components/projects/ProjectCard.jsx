import { Link } from 'react-router-dom';
import Icon from '../common/Icon';
import { dateTime } from '../../utils/format';

export default function ProjectCard({ project, index = 0 }) {
  return (
    <article className="project-card" style={{ animationDelay: `${index * 0.07}s` }}>
      <h3 className="project-name">{project.name}</h3>
      <p className="project-desc">{project.description || 'No description added yet.'}</p>
      <div className="project-foot">
        <span className="muted small">Created {dateTime(project.createdAt)}</span>
        <Link to={`/projects/${project.id}`} className="view-more">
          View more <Icon name="arrowRight" size={15} />
        </Link>
      </div>
    </article>
  );
}