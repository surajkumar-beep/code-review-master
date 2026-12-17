import { api } from './client';

export const adminStats = () => api.get('/api/admin/stats');
export const adminUsers = (search = '', page = 0) =>
  api.get(`/api/admin/users?search=${encodeURIComponent(search)}&page=${page}&size=20`);
export const adminChangeRole = (id, globalRole) => api.patch(`/api/admin/users/${id}/role`, { globalRole });
export const adminChangeStatus = (id, enabled) => api.patch(`/api/admin/users/${id}/status`, { enabled });
export const adminResetPassword = (id, newPassword) =>
  api.post(`/api/admin/users/${id}/reset-password`, { newPassword });
export const adminProjects = () => api.get('/api/admin/projects?size=100');
export const adminDeleteProject = (id) => api.delete(`/api/admin/projects/${id}`);
export const adminAudit = (page = 0) => api.get(`/api/admin/audit?page=${page}&size=20`);