import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { listNotifications, markAllRead, markNotificationRead } from '../../api/notifications';
import EmptyState from '../../components/common/EmptyState';
import { SkeletonLines } from '../../components/common/Skeleton';
import { dateTime } from '../../utils/format';

export default function NotificationsPage() {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { data, isLoading, error } = useQuery({ queryKey: ['notifications'], queryFn: listNotifications });

  const refresh = () => {
    queryClient.invalidateQueries({ queryKey: ['notifications'] });
    queryClient.invalidateQueries({ queryKey: ['unread'] });
  };

  const readOne = useMutation({ mutationFn: markNotificationRead, onSuccess: refresh });
  const readAll = useMutation({ mutationFn: markAllRead, onSuccess: refresh });

  const open = (n) => {
    if (!n.read) readOne.mutate(n.id);
    if (n.reviewRequestId) navigate(`/reviews/${n.reviewRequestId}`);
  };

  const hasUnread = !!data?.some((n) => !n.read);

  return (
    <div className="page-stack">
      <div className="page-head">
        <div>
          <p className="eyebrow">Inbox</p>
          <h1 className="page-title">Notifications</h1>
        </div>
        <button type="button" className="btn ghost" onClick={() => readAll.mutate()} disabled={!hasUnread}>
          Mark all read
        </button>
      </div>

      {isLoading && <SkeletonLines rows={4} />}
      {error && <p className="error">{error.message}</p>}

      {data?.length > 0 && (
        <ul className="notif-list">
          {data.map((n, i) => (
            <li
              key={n.id}
              className={`notif-item ${n.read ? '' : 'is-unread'}`}
              style={{ animationDelay: `${i * 0.05}s` }}
            >
              <div className="notif-main">
                <span>{n.message}</span>
                <small>{dateTime(n.createdAt)}</small>
              </div>
              <button type="button" className="btn sm ghost" onClick={() => open(n)}>
                {n.reviewRequestId ? 'Open review' : 'Mark read'}
              </button>
            </li>
          ))}
        </ul>
      )}

      {data && !data.length && (
        <section className="panel">
          <EmptyState icon="message" title="No notifications" text="Review requests, comments and decisions will show up here." />
        </section>
      )}
    </div>
  );
}