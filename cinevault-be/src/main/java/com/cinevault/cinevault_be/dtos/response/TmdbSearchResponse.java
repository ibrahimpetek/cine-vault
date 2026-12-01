
package com.cinevault.cinevault_be.dtos.response;

import java.util.List;

public record TmdbSearchResponse(
        int page,
        int totalPages,
        long totalResults,
        List<TmdbMovie> results
) {

    public record TmdbMovie(
            long tmdbId,
            String title,
            String originalTitle,
            String overview,
            String releaseDate,
            String posterUrl,
            double voteAverage
    ) {
    }
}