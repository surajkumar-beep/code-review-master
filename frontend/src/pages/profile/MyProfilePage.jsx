import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { getMyProfile } from '../../api/users';
import ProfileCard from '../../components/profile/ProfileCard';
import EditProfileModal from '../../components/profile/EditProfileModal';
import UserSearch from '../../components/common/UserSearch';
import Icon from '../../components/common/Icon';
import { SkeletonCard } from '../../components/common/Skeleton';

export default function MyProfilePage() {
  const navigate = useNavigate();
  const [editing, setEditing] = useState(false);
  const { data: profile, isLoading, error } = useQuery({ queryKey: ['profile', 'me'], queryFn: getMyProfile });

  if (isLoading) return <SkeletonCard height={260} />;
  if (error) return <p className="error">{error.message}</p>;

  return (
    <div className="page-stack">
      <ProfileCard
        profile={profile}
        actions={
          <button type="button" className="btn" onClick={() => setEditing(true)}>
            <Icon name="edit" size={15} /> Edit profile
          </button>
        }
      />

      <section className="panel">
        <div className="panel-head">
          <div>
            <h3>Find a teammate</h3>
            <p className="panel-sub">Search by name or email to view their profile</p>
          </div>
        </div>
        <UserSearch placeholder="Start typing a name or email" onSelect={(u) => navigate(`/users/${u.id}`)} />
      </section>

      <EditProfileModal open={editing} onClose={() => setEditing(false)} profile={profile} />
    </div>
  );
}