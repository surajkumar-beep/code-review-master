import { api, rawApi } from './client';

export const getMyProfile = () => api.get('/api/users/me/profile');

export const updateMyProfile = (data) => api.put('/api/users/me/profile', data);

export function uploadMyPicture(file) {
  const form = new FormData();
  form.append('file', file);
  return api.post('/api/users/me/profile-picture', form);
}

export const getUserProfile = (id) => api.get(`/api/users/${id}/profile`);

export const searchUsers = (q) => api.get(`/api/users/search?q=${encodeURIComponent(q)}`);

export function getPictureBlob(userId) {
  return rawApi
    .get(`/api/users/${userId}/profile-picture`, { responseType: 'blob' })
    .then((response) => response.data);
}