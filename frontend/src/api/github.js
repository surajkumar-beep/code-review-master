import { api } from './client';

const toRepo = (r) => ({
  id: r.id,
  name: r.name,
  fullName: r.fullName ?? r.full_name,
  defaultBranch: r.defaultBranch ?? r.default_branch,
  htmlUrl: r.htmlUrl ?? r.html_url,
  privateRepo: r.privateRepo ?? r.private ?? false,
});

export const getGithubStatus = () => api.get('/api/github/status');

export const connectGithub = (token) => api.post('/api/github/connect', { token });

export const disconnectGithub = () => api.delete('/api/github/connect');

export const listAvailableRepos = async () => {
  const repos = await api.get('/api/github/repositories');
  return repos.map(toRepo);
};