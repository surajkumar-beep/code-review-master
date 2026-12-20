import { useEffect, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { updateMyProfile, uploadMyPicture } from '../../api/users';
import Modal from '../common/Modal';
import FileDropzone from '../common/FileDropzone';
import Icon from '../common/Icon';
import ProfilePicture from './ProfilePicture';

export default function EditProfileModal({ open, onClose, profile }) {
  const queryClient = useQueryClient();
  const [fullName, setFullName] = useState('');
  const [bio, setBio] = useState('');
  const [years, setYears] = useState(0);
  const [skills, setSkills] = useState([]);
  const [skillInput, setSkillInput] = useState('');
  const [picture, setPicture] = useState(null);
  const [nameError, setNameError] = useState('');

  useEffect(() => {
    if (open && profile) {
      setFullName(profile.fullName || '');
      setBio(profile.bio || '');
      setYears(profile.experienceYears ?? 0);
      setSkills(profile.skills || []);
      setSkillInput('');
      setPicture(null);
      setNameError('');
    }
  }, [open, profile]);

  const addSkill = (raw) => {
    const value = raw.trim();
    if (value && !skills.includes(value) && skills.length < 30) setSkills([...skills, value]);
    setSkillInput('');
  };

  const save = useMutation({
    mutationFn: async () => {
      await updateMyProfile({
        fullName: fullName.trim(),
        bio: bio.trim(),
        experienceYears: Number(years) || 0,
        skills,
      });
      if (picture) await uploadMyPicture(picture);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['profile'] });
      queryClient.invalidateQueries({ queryKey: ['picture'] });
      onClose();
    },
  });

  const handleSave = () => {
    if (!fullName.trim()) {
      setNameError('Please enter your name');
      return;
    }
    setNameError('');
    save.mutate();
  };

  return (
    <Modal open={open} onClose={onClose} title="Edit profile" wide>
      <div className="edit-grid">
        <section className="edit-col">
          <p className="eyebrow">Profile picture</p>
          <div className="edit-avatar-row">
            <ProfilePicture userId={profile?.userId} fullName={profile?.fullName} size={72} />
            <span className="muted small">Your current picture</span>
          </div>
          <FileDropzone file={picture} onChange={setPicture} extensions={['jpg', 'jpeg', 'png', 'webp']} maxMB={10} />
        </section>

        <section className="edit-col">
          <label className="field">
            <span className="field-label">Full name</span>
            <input
              type="text"
              maxLength={100}
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
            />
            {nameError && <span className="error">{nameError}</span>}
          </label>
          <label className="field">
            <span className="field-label">Bio</span>
            <textarea rows={4} maxLength={500} value={bio} onChange={(e) => setBio(e.target.value)} />
            <span className="hint">{bio.length}/500</span>
          </label>
          <label className="field">
            <span className="field-label">Years of experience</span>
            <input type="number" min={0} max={60} value={years} onChange={(e) => setYears(e.target.value)} />
          </label>
          <div className="field">
            <span className="field-label">Skills</span>
            <div className="chip-input">
              {skills.map((s) => (
                <span key={s} className="chip">
                  {s}
                  <button type="button" onClick={() => setSkills(skills.filter((x) => x !== s))} aria-label={`Remove ${s}`}>×</button>
                </span>
              ))}
              <input
                value={skillInput}
                placeholder="Type a skill and press Enter"
                onChange={(e) => setSkillInput(e.target.value)}
                onKeyDown={(e) => {
                  if (e.key === 'Enter' || e.key === ',') {
                    e.preventDefault();
                    addSkill(skillInput);
                  }
                }}
              />
            </div>
          </div>
        </section>
      </div>

      {save.error && <p className="error">{save.error.message}</p>}
      <div className="row end modal-actions">
        <button type="button" className="btn ghost" onClick={onClose}>Cancel</button>
        <button type="button" className="btn" onClick={handleSave} disabled={save.isPending}>
          {save.isPending ? <span className="spinner" /> : <><Icon name="check" size={16} /> Save changes</>}
        </button>
      </div>
    </Modal>
  );
}