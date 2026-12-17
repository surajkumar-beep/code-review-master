import { api, rawApi } from './client';

export const listAttachments = (reviewId) => api.get(`/api/review-requests/${reviewId}/attachments`);

export function uploadAttachment(reviewId, file, commentId) {
  const form = new FormData();
  form.append('file', file);
  if (commentId) {
    form.append('commentId', commentId);
  }
  return api.post(`/api/review-requests/${reviewId}/attachments`, form);
}

export const deleteAttachment = (id) => api.delete(`/api/attachments/${id}`);

export async function downloadAttachment(attachment) {
  const response = await rawApi.get(`/api/attachments/${attachment.id}/download`, { responseType: 'blob' });
  const url = URL.createObjectURL(response.data);
  const link = document.createElement('a');
  link.href = url;
  link.download = attachment.originalName;
  link.click();
  URL.revokeObjectURL(url);
}