import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createProject } from '../../api/projects';
import Modal from '../common/Modal';
import Icon from '../common/Icon';

export default function CreateProjectModal({ open, onClose, onCreated }) {
  const queryClient = useQueryClient();
  const [name, setName] = useState('');
  const [description, setDescription] = useState('');

  const create = useMutation({
    mutationFn: () => createProject({ name: name.trim(), description: description.trim() || null }),
    onSuccess: (project) => {
      queryClient.invalidateQueries({ queryKey: ['projects'] });
      setName('');
      setDescription('');
      onCreated?.(project);
      onClose();
    },
  });

  return (
    <Modal open={open} onClose={onClose} title="Create a project">
      <form className="form-stack" onSubmit={(e) => { e.preventDefault(); create.mutate(); }}>
        <label className="field">
          <span className="field-label">Project name</span>
          <input value={name} onChange={(e) => setName(e.target.value)} maxLength={100} placeholder="e.g. Payments Service" required autoFocus />
        </label>
        <label className="field">
          <span className="field-label">Description</span>
          <textarea rows={3} value={description} onChange={(e) => setDescription(e.target.value)} maxLength={500} placeholder="What is this project about?" />
          <span className="hint">{description.length}/500</span>
        </label>
        {create.error && <p className="error">{create.error.message}</p>}
        <div className="row end modal-actions">
          <button type="button" className="btn ghost" onClick={onClose}>Cancel</button>
          <button type="submit" className="btn" disabled={!name.trim() || create.isPending}>
            {create.isPending ? <span className="spinner" /> : <><Icon name="plus" size={16} /> Create project</>}
          </button>
        </div>
      </form>
    </Modal>
  );
}