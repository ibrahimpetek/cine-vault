import { request } from './client';

export const tmdbApi = {
  search: (query, page = 1) =>
    request(`/api/tmdb/search?query=${encodeURIComponent(query)}&page=${page}`),

  popular: (page = 1) => request(`/api/tmdb/popular?page=${page}`),

  movie: (tmdbId) => request(`/api/tmdb/movies/${tmdbId}`),
};