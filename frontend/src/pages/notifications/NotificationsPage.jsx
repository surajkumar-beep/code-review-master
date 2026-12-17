import { useNavigate } from 'react-router-dom';
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { listNotifications, markAllRead, markNotificationRead } from '../../api/notifications';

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

  return (
    <div className="page-stack">
      <div className="row between">
        <h2>Notifications</h2>
        <button
          className="button secondary"
          onClick={() => readAll.mutate()}
          disabled={!data?.some((n) => !n.read)}
        >
          Mark all read
        </button>
      </div>
      {isLoading && <p>Loading...</p>}
      {error && <p className="error">{error.message}</p>}
      <div className="card">
        <ul className="list">
          {data?.map((n) => (
            <li key={n.id} className={n.read ? '' : 'notification-unread'}>
              {n.message} <span className="muted small">{new Date(n.createdAt).toLocaleString()}</span>{' '}
              <button className="link-button" onClick={() => open(n)}>
                {n.reviewRequestId ? 'Open review' : 'Mark read'}
              </button>
            </li>
          ))}
          {data && !data.length && <li className="muted">No notifications.</li>}
        </ul>
      </div>
    </div>
  );
}