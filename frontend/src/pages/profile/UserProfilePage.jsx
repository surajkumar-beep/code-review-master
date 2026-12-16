import { Link, useNavigate, useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { getUserProfile } from '../../api/users';
import ProfileCard from '../../components/profile/ProfileCard';
import UserSearch from '../../components/common/UserSearch';
import Icon from '../../components/common/Icon';
import { SkeletonCard } from '../../components/common/Skeleton';

export default function UserProfilePage() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { data, isLoading, error } = useQuery({
    queryKey: ['profile', id],
    queryFn: () => getUserProfile(id),
  });

  return (
    <div className="page-stack">
      <div className="row between">
        <Link to="/profile" className="btn ghost sm">
          <Icon name="chevronLeft" size={15} /> My profile
        </Link>
        <div className="search-slim">
          <UserSearch placeholder="Find another user" onSelect={(u) => navigate(`/users/${u.id}`)} />
        </div>
      </div>

      {isLoading && <SkeletonCard height={260} />}
      {error && <p className="error">{error.message}</p>}
      {data && <ProfileCard profile={data} />}
    </div>
  );
}