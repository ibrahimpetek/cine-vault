import { request } from './client';

export const libraryApi = {
  list: (status) => request(status ? `/api/library?status=${status}` : '/api/library'),

  saveTmdb: ({ tmdbId, status, myRating, review }) =>
    request('/api/library/tmdb', {
      method: 'POST',
      body: { tmdbId, status, myRating, review },
    }),

  remove: (itemId) => request(`/api/library/${itemId}`, { method: 'DELETE' }),
};