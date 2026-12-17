import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { submitDecision } from '../../api/reviews';
import StatusBadge from '../common/StatusBadge';
import EmptyState from '../common/EmptyState';
import Icon from '../common/Icon';
import { initials } from '../../utils/format';

const OPTIONS = [
  { value: 'APPROVED', label: 'Approve', icon: 'check', hint: 'Looks good to merge' },
  { value: 'CHANGES_REQUESTED', label: 'Request changes', icon: 'edit', hint: 'Needs a few updates' },
  { value: 'REJECTED', label: 'Reject', icon: 'close', hint: 'Should not be merged' },
];

export default function DecisionPanel({ reviewId, decisions, isAssigned, isAuthor }) {
  const queryClient = useQueryClient();
  const [note, setNote] = useState('');

  const submit = useMutation({
    mutationFn: (decision) => submitDecision(reviewId, decision, note.trim() || null),
    onSuccess: () => {
      setNote('');
      ['review', 'decisions', 'history'].forEach((k) => queryClient.invalidateQueries({ queryKey: [k, String(reviewId)] }));
    },
  });

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Decisions</h3>
          <p className="panel-sub">{decisions.length} response(s)</p>
        </div>
      </div>

      {isAuthor && <p className="ok-note">You cannot review your own pull request.</p>}
      {!isAuthor && !isAssigned && <p className="ok-note">Only assigned reviewers can submit a decision.</p>}

      {isAssigned && !isAuthor && (
        <>
          <textarea className="note-input" rows={2} maxLength={2000} value={note} onChange={(e) => setNote(e.target.value)} placeholder="Add an optional note" />
          <div className="decision-grid">
            {OPTIONS.map((o) => (
              <button key={o.value} type="button" className="decision-btn" onClick={() => submit.mutate(o.value)} disabled={submit.isPending}>
                <Icon name={o.icon} size={18} />
                <strong>{o.label}</strong>
                <small>{o.hint}</small>
              </button>
            ))}
          </div>
        </>
      )}

      {submit.error && <p className="error">{submit.error.message}</p>}

      <ul className="list-plain" style={{ marginTop: '1.1rem' }}>
        {decisions.map((d, i) => (
          <li key={d.reviewerId} className="row-item" style={{ animationDelay: `${i * 0.05}s` }}>
            <span className="avatar-xs">{initials(d.reviewerName)}</span>
            <div className="grow">
              <strong>{d.reviewerName}</strong>
              {d.note && <small>{d.note}</small>}
            </div>
            <StatusBadge status={d.decision} />
          </li>
        ))}
      </ul>
      {!decisions.length && <EmptyState icon="check" title="No decisions yet" />}
    </section>
  );
}