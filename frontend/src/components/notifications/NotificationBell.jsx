import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { unreadCount } from '../../api/notifications';

export default function NotificationBell() {
  const { data: count = 0 } = useQuery({
    queryKey: ['unread'],
    queryFn: unreadCount,
    refetchInterval: 30000,
  });

  return (
    <Link to="/notifications" className="bell" title="Notifications">
      🔔{count > 0 && <span className="bell-count">{count}</span>}
    </Link>
  );
}