import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { deleteAttachment, downloadAttachment, uploadAttachment } from '../../api/attachments';
import FileDropzone from '../common/FileDropzone';
import Icon from '../common/Icon';
import EmptyState from '../common/EmptyState';
import { dateTime, formatBytes } from '../../utils/format';

const EXTENSIONS = ['png', 'jpg', 'jpeg', 'gif', 'webp', 'pdf', 'txt', 'md', 'log', 'json', 'zip'];

export default function AttachmentsPanel({ reviewId, attachments, comments, userId }) {
  const queryClient = useQueryClient();
  const [file, setFile] = useState(null);
  const [commentId, setCommentId] = useState('');
  const [error, setError] = useState('');

  const refresh = () => ['attachments', 'history'].forEach((k) => queryClient.invalidateQueries({ queryKey: [k, String(reviewId)] }));

  const upload = useMutation({
    mutationFn: () => uploadAttachment(reviewId, file, commentId),
    onSuccess: () => {
      setFile(null);
      setCommentId('');
      setError('');
      refresh();
    },
    onError: (e) => setError(e.message),
  });

  const remove = useMutation({
    mutationFn: deleteAttachment,
    onSuccess: refresh,
    onError: (e) => setError(e.message),
  });

  const download = async (a) => {
    setError('');
    try {
      await downloadAttachment(a);
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <section className="panel">
      <div className="panel-head">
        <div>
          <h3>Attachments</h3>
          <p className="panel-sub">{attachments.length} file(s) shared on this review</p>
        </div>
      </div>

      <div className="attach-controls">
        <FileDropzone file={file} onChange={setFile} extensions={EXTENSIONS} maxMB={10} />
        <div className="row between">
          <select value={commentId} onChange={(e) => setCommentId(e.target.value)} style={{ minWidth: 240 }}>
            <option value="">Attach to the whole review</option>
            {comments.map((c) => (
              <option key={c.id} value={c.id}>Comment on {c.filePath}, line {c.line}</option>
            ))}
          </select>
          <button className="btn" disabled={!file || upload.isPending} onClick={() => upload.mutate()}>
            {upload.isPending ? <span className="spinner" /> : <><Icon name="upload" size={15} /> Upload file</>}
          </button>
        </div>
      </div>

      {error && <p className="error" style={{ marginTop: '.8rem' }}>{error}</p>}

      <ul className="list-plain" style={{ marginTop: '1.1rem' }}>
        {attachments.map((a, i) => (
          <li key={a.id} className="row-item" style={{ animationDelay: `${i * 0.05}s` }}>
            <span className="file-icon"><Icon name="file" size={17} /></span>
            <div className="grow">
              <strong>{a.originalName}</strong>
              <small>{formatBytes(a.sizeBytes)} · {a.uploadedByName} · {dateTime(a.createdAt)}{a.commentId ? ' · on a comment' : ''}</small>
            </div>
            <button type="button" className="btn sm ghost" onClick={() => download(a)}>
              <Icon name="download" size={14} /> Download
            </button>
            {a.uploadedById === userId && (
              <button type="button" className="icon-btn sm" onClick={() => remove.mutate(a.id)} aria-label="Delete attachment">
                <Icon name="trash" size={14} />
              </button>
            )}
          </li>
        ))}
      </ul>
      {!attachments.length && <EmptyState icon="upload" title="No attachments yet" text="Share screenshots, logs or documents with the review." />}
    </section>
  );
}