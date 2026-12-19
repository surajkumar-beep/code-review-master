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
    const status = error.response?.status;
    if (status === 401) {
      localStorage.removeItem(TOKEN_KEY);
    }
    const message = error.response?.data?.message || 'Something went wrong. Please try again.';
    const err = new Error(message);
    err.status = status;
    return Promise.reject(err);
  }
);