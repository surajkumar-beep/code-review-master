import { api, TOKEN_KEY } from './client';

function saveSession(result) {
  localStorage.setItem(TOKEN_KEY, result.token);
  return result.user;
}

export function register(data) {
  return api.post('/api/auth/register', data);
}

export async function verifyEmail(email, otp) {
  return saveSession(await api.post('/api/auth/verify-email', { email, otp }));
}

export async function login(data) {
  return saveSession(await api.post('/api/auth/login', data));
}

export function logout() {
  localStorage.removeItem(TOKEN_KEY);
}

export function forgotPassword(email) {
  return api.post('/api/auth/forgot-password', { email });
}

export function resetPassword(email, otp, newPassword) {
  return api.post('/api/auth/reset-password', { email, otp, newPassword });
}

export function fetchMe() {
  return api.get('/api/auth/me');
}