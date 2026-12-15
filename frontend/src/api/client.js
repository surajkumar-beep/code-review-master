import axios from 'axios';

export const TOKEN_KEY = 'crp_token';
const baseURL = import.meta.env.VITE_API_URL;

function attachToken(config) {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
}

export const rawApi = axios.create({ baseURL });
rawApi.interceptors.request.use(attachToken);

export const api = axios.create({ baseURL });
api.interceptors.request.use(attachToken);
api.interceptors.response.use(
  (response) => response.data.data,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem(TOKEN_KEY);
    }
    const message = error.response?.data?.message || 'Something went wrong. Please try again.';
    return Promise.reject(new Error(message));
  }
);