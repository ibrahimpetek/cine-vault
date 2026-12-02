import { request } from './client';

export const authApi = {
  login: (identifier, password) =>
    request('/api/auth/login', { method: 'POST', body: { identifier, password }, auth: false }),

  register: (username, email, password) =>
    request('/api/auth/register', { method: 'POST', body: { username, email, password }, auth: false }),

  me: () => request('/api/auth/me'),

  forgotPassword: (email) =>
    request('/api/auth/forgot-password', { method: 'POST', body: { email }, auth: false }),

  resetPassword: (token, newPassword) =>
    request('/api/auth/reset-password', { method: 'POST', body: { token, newPassword }, auth: false }),
};