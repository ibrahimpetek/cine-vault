package com.cinevault.cinevault_be.dtos.response;

import java.time.LocalDate;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class MovieResponse {

    private final Long id;
    private final Long tmdbId;
    private final String title;
    private final String description;
    private final LocalDate releaseDate;
    private final Integer durationMinutes;
    private final String posterUrl;
    private final String trailerUrl;
    private final Double averageRating;
    private final Set<GenreResponse> genres;
}