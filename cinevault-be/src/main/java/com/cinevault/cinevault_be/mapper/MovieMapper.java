package com.cinevault.cinevault_be.mapper;

import com.cinevault.cinevault_be.dtos.request.MovieRequest;
import com.cinevault.cinevault_be.dtos.response.MovieResponse;
import com.cinevault.cinevault_be.entity.Genre;
import com.cinevault.cinevault_be.entity.Movie;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class MovieMapper {

    private final GenreMapper genreMapper;

    public MovieMapper(GenreMapper genreMapper) {
        this.genreMapper = genreMapper;
    }

    public Movie toEntity(MovieRequest request, Set<Genre> genres) {
        if (request == null) {
            return null;
        }

        Movie movie = new Movie();
        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());
        movie.setGenres(genres != null ? new HashSet<>(genres) : new HashSet<>());
        return movie;
    }

    public void updateEntity(Movie movie, MovieRequest request, Set<Genre> genres) {
        if (movie == null || request == null) {
            return;
        }

        movie.setTitle(request.getTitle());
        movie.setDescription(request.getDescription());
        movie.setReleaseDate(request.getReleaseDate());
        movie.setDurationMinutes(request.getDurationMinutes());
        movie.setPosterUrl(request.getPosterUrl());
        movie.setTrailerUrl(request.getTrailerUrl());
        if (genres != null) {
            movie.setGenres(new HashSet<>(genres));
        }
    }

    public MovieResponse toResponse(Movie movie) {
        if (movie == null) {
            return null;
        }

        return MovieResponse.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .tmdbId(movie.getTmdbId())
                .description(movie.getDescription())
                .releaseDate(movie.getReleaseDate())
                .durationMinutes(movie.getDurationMinutes())
                .posterUrl(movie.getPosterUrl())
                .trailerUrl(movie.getTrailerUrl())
                .averageRating(movie.getAverageRating())
                .genres(genreMapper.toResponseSet(movie.getGenres()))
                .build();
    }
}
