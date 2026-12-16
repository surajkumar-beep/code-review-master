import { useEffect, useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { addMember } from '../../api/projects';
import Modal from '../common/Modal';
import UserSearch from '../common/UserSearch';
import Icon from '../common/Icon';
import { initials } from '../../utils/format';

const ROLES = [
  { value: 'PROJECT_MANAGER', label: 'Manager', hint: 'Manages members, repositories and reviews' },
  { value: 'DEVELOPER', label: 'Developer', hint: 'Creates reviews and joins discussions' },
  { value: 'REVIEWER', label: 'Reviewer', hint: 'Reviews code and submits decisions' },
];

export default function AddMemberModal({ open, onClose, projectId, existingIds = [] }) {
  const queryClient = useQueryClient();
  const [picked, setPicked] = useState(null);
  const [role, setRole] = useState('DEVELOPER');

  useEffect(() => {
    if (open) {
      setPicked(null);
      setRole('DEVELOPER');
    }
  }, [open]);

  const add = useMutation({
    mutationFn: () => addMember(projectId, { userId: picked.id, projectRole: role }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['members', String(projectId)] });
      onClose();
    },
  });

  return (
    <Modal open={open} onClose={onClose} title="Add a member">
      {picked ? (
        <div className="picked-user">
          <span className="avatar-sm">{initials(picked.fullName)}</span>
          <div className="menu-text">
            <strong>{picked.fullName}</strong>
            <small>{picked.email}</small>
          </div>
          <button type="button" className="link-button" onClick={() => setPicked(null)}>Change</button>
        </div>
      ) : (
        <UserSearch
          key={String(open)}
          autoFocus
          excludeIds={existingIds}
          onSelect={setPicked}
          placeholder="Search by name or email"
        />
      )}

      <p className="field-label role-label">Role in this project</p>
      <div className="role-options">
        {ROLES.map((r) => (
          <button
            key={r.value}
            type="button"
            className={`role-option ${role === r.value ? 'selected' : ''}`}
            onClick={() => setRole(r.value)}
          >
            <strong>{r.label}</strong>
            <small>{r.hint}</small>
          </button>
        ))}
      </div>

      {add.error && <p className="error">{add.error.message}</p>}
      <div className="row end modal-actions">
        <button type="button" className="btn ghost" onClick={onClose}>Cancel</button>
        <button type="button" className="btn" disabled={!picked || add.isPending} onClick={() => add.mutate()}>
          {add.isPending ? <span className="spinner" /> : <><Icon name="plus" size={16} /> Add member</>}
        </button>
      </div>
    </Modal>
  );
}