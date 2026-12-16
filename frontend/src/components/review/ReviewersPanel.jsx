import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { assignReviewer, removeReviewer } from '../../api/reviews';
import Icon from '../common/Icon';
import EmptyState from '../common/EmptyState';
import { dateTime, initials } from '../../utils/format';

export default function ReviewersPanel({ reviewId, reviewers, members, authorId, canManage }) {
  const queryClient = useQueryClient();
  const [userId, setUserId] = useState('');
  const [deadline, setDeadline] = useState('');

  const candidates = members.filter(
    (m) => m.userId !== authorId && !reviewers.some((r) => r.userId === m.userId)
  );

  const refresh = () => ['review', 'history'].forEach((k) => queryClient.invalidateQueries({ queryKey: [k, String(reviewId)] }));

  const assign = useMutation({
    mutationFn: () => assignReviewer(reviewId, Number(userId), deadline ? new Date(deadline).toISOString() : null),
    onSuccess: () => {
      setUserId('');
      setDeadline('');
      refresh();
    },
  });

  const remove = useMutation({
    mutationFn: (id) => removeReviewer(reviewId, id),
    onSuccess: refresh,
  });

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Reviewers</h3>
          <p className="panel-sub">{reviewers.length} assigned</p>
        </div>
      </div>

      <ul className="list-plain">
        {reviewers.map((r, i) => (
          <li key={r.userId} className="row-item" style={{ animationDelay: `${i * 0.05}s` }}>
            <span className="avatar-xs">{initials(r.fullName)}</span>
            <div className="grow">
              <strong>{r.fullName}</strong>
              {r.deadline && (
                <small><Icon name="clock" size={12} /> Due {dateTime(r.deadline)}</small>
              )}
            </div>
            {canManage && (
              <button type="button" className="icon-btn sm" onClick={() => remove.mutate(r.userId)} aria-label="Remove reviewer">
                <Icon name="close" size={14} />
              </button>
            )}
          </li>
        ))}
      </ul>
      {!reviewers.length && <EmptyState icon="users" title="No reviewers yet" text="Assign project members to review this pull request." />}

      {canManage && (
        <form className="assign-form" onSubmit={(e) => { e.preventDefault(); assign.mutate(); }}>
          <select value={userId} onChange={(e) => setUserId(e.target.value)} required>
            <option value="">Choose a project member</option>
            {candidates.map((m) => <option key={m.userId} value={m.userId}>{m.fullName}</option>)}
          </select>
          <input type="datetime-local" value={deadline} onChange={(e) => setDeadline(e.target.value)} aria-label="Deadline" />
          <button className="btn" type="submit" disabled={!userId || assign.isPending}>
            {assign.isPending ? <span className="spinner" /> : <><Icon name="plus" size={15} /> Assign</>}
          </button>
        </form>
      )}
      {(assign.error || remove.error) && <p className="error">{(assign.error || remove.error).message}</p>}
    </section>
  );
}