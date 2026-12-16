import ProfilePicture from './ProfilePicture';
import Icon from '../common/Icon';

export default function ProfileCard({ profile, actions }) {
  const isAdmin = profile.globalRole === 'ADMIN';

  return (
    <section className="panel profile-card-plain">
      <div className="profile-top">
        <div className="profile-avatar">
          <ProfilePicture userId={profile.userId} fullName={profile.fullName} size={96} />
        </div>
        <div className="profile-id">
          <h2>{profile.fullName}</h2>
          <p className="muted">
            <Icon name="mail" size={14} /> {profile.email}
          </p>
          <span className={`role-chip ${isAdmin ? 'solid' : ''}`}>{profile.globalRole}</span>
        </div>
        {actions && <div className="profile-actions">{actions}</div>}
      </div>

      <div className="profile-stats">
        <div>
          <strong>{profile.experienceYears}</strong>
          <span>Years of experience</span>
        </div>
        <div>
          <strong>{profile.skills?.length || 0}</strong>
          <span>Skills</span>
        </div>
      </div>

      <div className="profile-extra">
        <p className="bio">{profile.bio || 'No bio yet. Edit your profile to add one.'}</p>
        {profile.skills?.length ? (
          <div className="chips">
            {profile.skills.map((s) => (
              <span key={s} className="chip">{s}</span>
            ))}
          </div>
        ) : (
          <p className="muted small">No skills added yet.</p>
        )}
      </div>
    </section>
  );
}