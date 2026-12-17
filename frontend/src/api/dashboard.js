import { api } from './client';

export const getDashboard = () => api.get('/api/dashboard');

export const getMetrics = () => api.get('/api/dashboard/metrics');