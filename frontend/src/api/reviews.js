import { api } from './client';

export const listProjectReviews = (projectId, status = '') =>
  api.get(`/api/projects/${projectId}/review-requests${status ? `?status=${status}` : ''}`);
export const createReview = (repoId, pullNumber) =>
  api.post(`/api/repositories/${repoId}/review-requests`, { pullNumber });
export const getReview = (id) => api.get(`/api/review-requests/${id}`);
export const refreshReview = (id) => api.post(`/api/review-requests/${id}/refresh`);
export const assignReviewer = (id, userId, deadline) =>
  api.post(`/api/review-requests/${id}/reviewers`, { userId, deadline });
export const removeReviewer = (id, userId) => api.delete(`/api/review-requests/${id}/reviewers/${userId}`);
export const getDiff = (id) => api.get(`/api/review-requests/${id}/diff`);
export const listComments = (id) => api.get(`/api/review-requests/${id}/comments`);
export const addComment = (id, body) => api.post(`/api/review-requests/${id}/comments`, body);
export const addSuggestion = (id, body) => api.post(`/api/review-requests/${id}/suggestions`, body);
export const deleteComment = (commentId) => api.delete(`/api/comments/${commentId}`);
export const replyToComment = (commentId, body) => api.post(`/api/comments/${commentId}/replies`, { body });
export const resolveThread = (commentId) => api.post(`/api/comments/${commentId}/resolve`);
export const reopenThread = (commentId) => api.post(`/api/comments/${commentId}/unresolve`);
export const listDecisions = (id) => api.get(`/api/review-requests/${id}/decisions`);
export const submitDecision = (id, decision, note) =>
  api.post(`/api/review-requests/${id}/decisions`, { decision, note });
export const listChat = (id) => api.get(`/api/review-requests/${id}/chat`);
export const sendChat = (id, body) => api.post(`/api/review-requests/${id}/chat`, { body });
export const runRules = (id) => api.post(`/api/review-requests/${id}/analysis/rules`);
export const runAi = (id) => api.post(`/api/review-requests/${id}/analysis/ai`);
export const listAnalysis = (id) => api.get(`/api/review-requests/${id}/analysis`);
export const getHistory = (id) => api.get(`/api/review-requests/${id}/history`);