import { api } from './client';

export const listProjects = () => api.get('/api/projects?size=100');
export const createProject = (body) => api.post('/api/projects', body);
export const getProject = (id) => api.get(`/api/projects/${id}`);
export const updateProject = (id, body) => api.put(`/api/projects/${id}`, body);
export const deleteProject = (id) => api.delete(`/api/projects/${id}`);
export const listMembers = (id) => api.get(`/api/projects/${id}/members`);
export const addMember = (id, body) => api.post(`/api/projects/${id}/members`, body);
export const changeMemberRole = (id, userId, projectRole) =>
  api.patch(`/api/projects/${id}/members/${userId}`, { projectRole });
export const removeMember = (id, userId) => api.delete(`/api/projects/${id}/members/${userId}`);
export const listProjectRepos = (id) => api.get(`/api/projects/${id}/repositories`);
export const importRepo = (id, fullName) => api.post(`/api/projects/${id}/repositories`, { fullName });
export const removeRepo = (id, repoId) => api.delete(`/api/projects/${id}/repositories/${repoId}`);
export const getProjectStats = (id) => api.get(`/api/projects/${id}/stats`);