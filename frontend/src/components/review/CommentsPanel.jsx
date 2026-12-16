import { useState } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { addComment, addSuggestion, deleteComment, reopenThread, replyToComment, resolveThread } from '../../api/reviews';
import Icon from '../common/Icon';
import EmptyState from '../common/EmptyState';
import { dateTime, initials } from '../../utils/format';

function Thread({ root, replies, act, userId, index }) {
  const [reply, setReply] = useState('');
  const all = [root, ...replies];

  return (
    <div className={`thread ${root.resolved ? 'is-resolved' : ''}`} style={{ animationDelay: `${index * 0.05}s` }}>
      <div className="thread-head">
        <span className="loc">
          <Icon name="file" size={13} />
          {root.filePath}
          <i>{root.side === 'LEFT' ? 'Old' : 'New'} · line {root.line}</i>
        </span>
        <span className="row">
          {root.resolved && <span className="pill-sm">Resolved</span>}
          <button
            type="button"
            className="btn sm ghost"
            onClick={() => act(() => (root.resolved ? reopenThread(root.id) : resolveThread(root.id)))}
          >
            <Icon name="check" size={14} /> {root.resolved ? 'Reopen' : 'Resolve'}
          </button>
        </span>
      </div>

      {root.suggestedCode && (
        <pre className="suggestion">
          <span>Suggested change</span>
          {root.suggestedCode}
        </pre>
      )}

      <div>
        {all.map((c) => (
          <div key={c.id} className="bubble">
            <span className="avatar-xs">{initials(c.authorName)}</span>
            <div className="bubble-main">
              <div className="bubble-meta">
                <strong>{c.authorName}</strong>
                <time>{dateTime(c.createdAt)}</time>
                {c.authorId === userId && (
                  <button type="button" className="link-button danger" onClick={() => act(() => deleteComment(c.id))}>
                    Delete
                  </button>
                )}
              </div>
              <p>{c.body}</p>
            </div>
          </div>
        ))}
      </div>

      {!root.resolved && (
        <form
          className="reply-row"
          onSubmit={(e) => {
            e.preventDefault();
            if (!reply.trim()) return;
            act(async () => {
              await replyToComment(root.id, reply.trim());
              setReply('');
            });
          }}
        >
          <input value={reply} onChange={(e) => setReply(e.target.value)} placeholder="Write a reply…" maxLength={2000} />
          <button className="btn sm" type="submit" disabled={!reply.trim()}>Reply</button>
        </form>
      )}
    </div>
  );
}

export default function CommentsPanel({ reviewId, comments, target, onClearTarget, userId }) {
  const queryClient = useQueryClient();
  const [body, setBody] = useState('');
  const [suggest, setSuggest] = useState(false);
  const [code, setCode] = useState('');
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(false);

  const refresh = () => ['comments', 'history'].forEach((k) => queryClient.invalidateQueries({ queryKey: [k, String(reviewId)] }));

  const act = async (action) => {
    setError('');
    setBusy(true);
    try {
      await action();
      refresh();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  };

  const submit = (e) => {
    e.preventDefault();
    if (!target) return;
    act(async () => {
      if (suggest && target.side === 'RIGHT') {
        await addSuggestion(reviewId, { filePath: target.filePath, line: target.line, body: body.trim(), suggestedCode: code });
      } else {
        await addComment(reviewId, { ...target, body: body.trim() });
      }
      setBody('');
      setCode('');
      setSuggest(false);
      onClearTarget();
    });
  };

  const roots = comments.filter((c) => !c.parentId);
  const repliesOf = (id) => comments.filter((c) => c.parentId === id);

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Discussion</h3>
          <p className="panel-sub">{roots.length} thread(s)</p>
        </div>
      </div>

      <form className="composer" onSubmit={submit}>
        {target ? (
          <>
            <div className="composer-target">
              <span><Icon name="message" size={14} /> {target.filePath} · {target.side === 'LEFT' ? 'Old' : 'New'} line {target.line}</span>
              <button type="button" className="link-button" onClick={onClearTarget}>Cancel</button>
            </div>
            <textarea rows={3} maxLength={2000} value={body} onChange={(e) => setBody(e.target.value)} placeholder="Share your feedback…" required />
            {target.side === 'RIGHT' && (
              <label className="toggle">
                <input type="checkbox" checked={suggest} onChange={(e) => setSuggest(e.target.checked)} />
                <span className="toggle-ui" />
                Suggest replacement code
              </label>
            )}
            {suggest && (
              <textarea className="code-input" rows={3} value={code} onChange={(e) => setCode(e.target.value)} placeholder="Replacement code" required />
            )}
            <div className="row end">
              <button className="btn" type="submit" disabled={busy || !body.trim()}>
                {busy ? <span className="spinner" /> : 'Post comment'}
              </button>
            </div>
          </>
        ) : (
          <p className="composer-hint muted small">
            <Icon name="message" size={14} /> Click the comment icon on any diff line to start a discussion.
          </p>
        )}
      </form>

      {error && <p className="error">{error}</p>}

      <div className="threads">
        {roots.map((root, i) => (
          <Thread key={root.id} root={root} replies={repliesOf(root.id)} act={act} userId={userId} index={i} />
        ))}
        {!roots.length && <EmptyState icon="message" title="No discussion yet" text="Comments on the diff will appear here." />}
      </div>
    </section>
  );
}