
package com.cinevault.cinevault_be.dtos.response;

import java.util.List;

public record TmdbMovieDetailResponse(
        long tmdbId,
        String title,
        String originalTitle,
        String tagline,
        String overview,
        String releaseDate,
        Integer runtimeMinutes,
        String posterUrl,
        String backdropUrl,
        double voteAverage,
        int voteCount,
        List<String> genres,
        String trailerUrl
) {
}