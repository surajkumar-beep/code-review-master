import { api, TOKEN_KEY } from './client';

export async function register(data) {
  const result = await api.post('/api/auth/register', data);
  localStorage.setItem(TOKEN_KEY, result.token);
  return result.user;
}

export async function login(data) {
  const result = await api.post('/api/auth/login', data);
  localStorage.setItem(TOKEN_KEY, result.token);
  return result.user;
}

export function logout() {
  localStorage.removeItem(TOKEN_KEY);
}

export function forgotPassword(email) {
  return api.post('/api/auth/forgot-password', { email });
}

export function resetPassword(token, newPassword) {
  return api.post('/api/auth/reset-password', { token, newPassword });
}

export function fetchMe() {
  return api.get('/api/auth/me');
}