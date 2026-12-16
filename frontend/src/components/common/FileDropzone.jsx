import { useState } from 'react';
import Icon from './Icon';
import Modal from './Modal';
import { fileExt, formatBytes } from '../../utils/format';

export default function FileDropzone({ file, onChange, extensions, maxMB = 10 }) {
  const [over, setOver] = useState(false);
  const [alert, setAlert] = useState('');
  const allowed = extensions.map((e) => e.toUpperCase()).join(', ');

  const accept = (incoming) => {
    if (!incoming) return;
    if (!extensions.includes(fileExt(incoming.name))) {
      setAlert(`"${incoming.name}" is not supported. Please upload only ${allowed} files.`);
      return;
    }
    if (incoming.size > maxMB * 1048576) {
      setAlert(`"${incoming.name}" is ${formatBytes(incoming.size)}. The maximum allowed size is ${maxMB} MB.`);
      return;
    }
    onChange(incoming);
  };

  return (
    <>
      {file ? (
        <div className="dropzone-file">
          <span className="dz-badge">{fileExt(file.name).toUpperCase() || 'FILE'}</span>
          <div className="dz-meta">
            <strong>{file.name}</strong>
            <small>{formatBytes(file.size)} · ready to upload</small>
          </div>
          <button type="button" className="icon-btn sm" onClick={() => onChange(null)} aria-label="Remove file">
            <Icon name="close" size={14} />
          </button>
        </div>
      ) : (
        <label
          className={`dropzone ${over ? 'over' : ''}`}
          onDragOver={(e) => { e.preventDefault(); setOver(true); }}
          onDragLeave={() => setOver(false)}
          onDrop={(e) => { e.preventDefault(); setOver(false); accept(e.dataTransfer.files[0]); }}
        >
          <input
            type="file"
            accept={extensions.map((e) => `.${e}`).join(',')}
            onChange={(e) => { accept(e.target.files[0]); e.target.value = ''; }}
          />
          <span className="dz-icon"><Icon name="upload" size={20} /></span>
          <strong>Drop a file here or click to browse</strong>
          <small>{allowed} · up to {maxMB} MB</small>
        </label>
      )}

      <Modal open={!!alert} onClose={() => setAlert('')} title="File not accepted">
        <p className="alert-text">{alert}</p>
        <div className="row end modal-actions">
          <button type="button" className="btn" onClick={() => setAlert('')}>Got it</button>
        </div>
      </Modal>
    </>
  );
}