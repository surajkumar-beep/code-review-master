import { useRef, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { getDiff, getHistory, getReview, listAnalysis, listChat, listComments, listDecisions, refreshReview } from '../../api/reviews';
import { listAttachments } from '../../api/attachments';
import { listMembers } from '../../api/projects';
import { useAuth } from '../../context/AuthContext';
import { useReviewRealtime } from '../../hooks/useReviewRealtime';
import StatusBadge from '../../components/common/StatusBadge';
import Icon from '../../components/common/Icon';
import { SkeletonCard, SkeletonLines } from '../../components/common/Skeleton';
import DiffViewer from '../../components/review/DiffViewer';
import CommentsPanel from '../../components/review/CommentsPanel';
import DecisionPanel from '../../components/review/DecisionPanel';
import ReviewersPanel from '../../components/review/ReviewersPanel';
import ChatPanel from '../../components/review/ChatPanel';
import AttachmentsPanel from '../../components/review/AttachmentsPanel';
import AnalysisPanel from '../../components/review/AnalysisPanel';
import HistoryPanel from '../../components/review/HistoryPanel';

const LIVE_KEYS = ['review', 'comments', 'decisions', 'chat', 'attachments', 'analysis', 'history'];

export default function ReviewDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const queryClient = useQueryClient();
  const [target, setTarget] = useState(null);
  const discussionRef = useRef(null);
  const selectLine = (line) => {
    setTarget(line);
    discussionRef.current?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };
  const review = useQuery({ queryKey: ['review', id], queryFn: () => getReview(id) });
  const members = useQuery({
    queryKey: ['members', String(review.data?.projectId)],
    queryFn: () => listMembers(review.data.projectId),
    enabled: !!review.data,
  });
  const diff = useQuery({ queryKey: ['diff', id], queryFn: () => getDiff(id) });
  const comments = useQuery({ queryKey: ['comments', id], queryFn: () => listComments(id) });
  const decisions = useQuery({ queryKey: ['decisions', id], queryFn: () => listDecisions(id) });
  const chat = useQuery({ queryKey: ['chat', id], queryFn: () => listChat(id) });
  const attachments = useQuery({ queryKey: ['attachments', id], queryFn: () => listAttachments(id) });
  const analysis = useQuery({ queryKey: ['analysis', id], queryFn: () => listAnalysis(id) });
  const history = useQuery({ queryKey: ['history', id], queryFn: () => getHistory(id) });

  const { presence, connected } = useReviewRealtime(id, () => {
    LIVE_KEYS.forEach((k) => queryClient.invalidateQueries({ queryKey: [k, id] }));
  });

  const refresh = useMutation({
    mutationFn: () => refreshReview(id),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['review', id] }),
  });

  if (review.isLoading) return <SkeletonCard height={200} />;
  if (review.error) return <p className="error">{review.error.message}</p>;

  const r = review.data;
  const memberList = members.data || [];
  const myRole = memberList.find((m) => m.userId === user.id)?.projectRole;
  const canManage = user.globalRole === 'ADMIN' || myRole === 'PROJECT_MANAGER';
  const isAuthor = r.createdById === user.id;
  const isAssigned = r.reviewers.some((x) => x.userId === user.id);
  const others = presence.filter((p) => p.userId !== user.id).map((p) => p.fullName);

  const commentCounts = (comments.data || []).reduce((acc, c) => {
    const key = `${c.filePath}:${c.side}:${c.line}`;
    acc[key] = (acc[key] || 0) + 1;
    return acc;
  }, {});

  return (
    <div className="page-stack">
      <section className="panel review-hero">
        <div className="review-hero-top">
          <div>
            <p className="eyebrow">Pull request #{r.pullNumber}</p>
            <h1>{r.title}</h1>
          </div>
          <StatusBadge status={r.status} />
        </div>

        <p className="review-meta">
          {r.authorLogin} wants to merge <code>{r.sourceBranch}</code> into <code>{r.targetBranch}</code>
        </p>

        <div className="review-hero-top">
          <div className="presence">
            <span className={`live-dot ${connected ? '' : 'off'}`} />
            {connected ? 'Live' : 'Connecting'}
            {others.length ? ` · Also viewing: ${others.join(', ')}` : ' · Only you are viewing'}
          </div>
          <div className="review-actions">
            <a className="btn ghost sm" href={r.htmlUrl} target="_blank" rel="noreferrer">
              <Icon name="external" size={14} /> View on GitHub
            </a>
            <button className="btn sm" onClick={() => refresh.mutate()} disabled={refresh.isPending}>
              {refresh.isPending ? <span className="spinner" /> : 'Refresh from GitHub'}
            </button>
          </div>
        </div>
        {refresh.error && <p className="error">{refresh.error.message}</p>}
      </section>

      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Modified files</h3>
            <p className="panel-sub">{diff.data?.length || 0} file(s) changed. Click the comment icon on any line to discuss it.</p>
          </div>
        </div>
        {diff.isLoading && <SkeletonLines rows={5} />}
        {diff.error && <p className="error">{diff.error.message}</p>}
        {diff.data && (
          <DiffViewer
            files={diff.data}
            commentCounts={commentCounts}
            onSelectLine={selectLine}
            target={target}
          />
        )}
      </section>

      <ReviewersPanel
        reviewId={id}
        reviewers={r.reviewers}
        members={memberList}
        authorId={r.createdById}
        canManage={canManage}
      />

      <DecisionPanel
        reviewId={id}
        decisions={decisions.data || []}
        isAssigned={isAssigned}
        isAuthor={isAuthor}
      />

      <div ref={discussionRef} style={{ scrollMarginTop: '5.5rem' }}>
        <CommentsPanel
          reviewId={id}
          comments={comments.data || []}
          target={target}
          onClearTarget={() => setTarget(null)}
          userId={user.id}
        />
      </div>

      <ChatPanel reviewId={id} messages={chat.data || []} userId={user.id} />

      <AttachmentsPanel
        reviewId={id}
        attachments={attachments.data || []}
        comments={comments.data || []}
        userId={user.id}
      />

      <AnalysisPanel reviewId={id} findings={analysis.data || []} />

      <HistoryPanel entries={history.data || []} />
    </div>
  );
}