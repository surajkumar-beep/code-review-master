import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { listProjects } from '../../api/projects';
import ProjectCard from '../../components/projects/ProjectCard';
import CreateProjectModal from '../../components/projects/CreateProjectModal';
import EmptyState from '../../components/common/EmptyState';
import Icon from '../../components/common/Icon';
import { SkeletonCard } from '../../components/common/Skeleton';

export default function ProjectsPage() {
  const [creating, setCreating] = useState(false);
  const { data, isLoading, error } = useQuery({ queryKey: ['projects'], queryFn: listProjects });
  const projects = data?.content || [];

  return (
    <div className="page-stack">
      <div className="page-head">
        <div>
          <p className="eyebrow">Workspace</p>
          <h1 className="page-title">Projects</h1>
        </div>
        <button type="button" className="btn" onClick={() => setCreating(true)}>
          <Icon name="plus" size={16} /> New project
        </button>
      </div>

      {error && <p className="error">{error.message}</p>}

      {isLoading && (
        <div className="project-grid">
          {[0, 1, 2].map((i) => <SkeletonCard key={i} height={170} />)}
        </div>
      )}

      {!isLoading && !projects.length && (
        <section className="panel">
          <EmptyState
            icon="projects"
            title="No projects yet"
            text="No projects yet, create a new one to start reviewing code with your team."
            action={
              <button className="btn" onClick={() => setCreating(true)}>
                <Icon name="plus" size={16} /> Create a new project
              </button>
            }
          />
        </section>
      )}

      {projects.length > 0 && (
        <div className="project-grid">
          {projects.map((p, i) => <ProjectCard key={p.id} project={p} index={i} />)}
        </div>
      )}

      <CreateProjectModal open={creating} onClose={() => setCreating(false)} />
    </div>
  );
}