package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.client.TmdbClient;
import com.cinevault.cinevault_be.config.TmdbProperties;
import com.cinevault.cinevault_be.dtos.response.TmdbSearchResponse;
import com.cinevault.cinevault_be.dtos.response.TmdbSearchResponse.TmdbMovie;
import com.cinevault.cinevault_be.exceptions.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TmdbService {

    private static final int MAX_QUERY_LENGTH = 100;
    private static final int MAX_PAGE = 500;

    private final TmdbClient tmdbClient;
    private final TmdbProperties properties;

    public TmdbSearchResponse search(String query, int page) {
        String text = query == null ? "" : query.trim();

        if (text.isEmpty()) {
            throw new BusinessRuleException("Arama metni boş olamaz");
        }
        if (text.length() > MAX_QUERY_LENGTH) {
            throw new BusinessRuleException("Arama metni en fazla " + MAX_QUERY_LENGTH + " karakter olabilir");
        }
        if (page < 1 || page > MAX_PAGE) {
            throw new BusinessRuleException("Sayfa numarası 1-" + MAX_PAGE + " arasında olmalıdır");
        }

        TmdbClient.SearchPayload payload = tmdbClient.searchMovies(text, page);

        List<TmdbClient.MoviePayload> rawResults = payload.results() != null ? payload.results() : List.of();
        List<TmdbMovie> movies = rawResults.stream()
                .filter(movie -> movie.id() != null)
                .map(this::toMovie)
                .toList();

        return new TmdbSearchResponse(
                payload.page() != null ? payload.page() : page,
                payload.totalPages() != null ? payload.totalPages() : 0,
                payload.totalResults() != null ? payload.totalResults() : 0L,
                movies
        );
    }

    private TmdbMovie toMovie(TmdbClient.MoviePayload movie) {
        String posterUrl = hasText(movie.posterPath())
                ? properties.getImageBaseUrl() + movie.posterPath()
                : null;
        String releaseDate = hasText(movie.releaseDate()) ? movie.releaseDate() : null;
        double rating = movie.voteAverage() != null ? Math.round(movie.voteAverage() * 10) / 10.0 : 0.0;

        return new TmdbMovie(
                movie.id(),
                movie.title(),
                movie.originalTitle(),
                movie.overview(),
                releaseDate,
                posterUrl,
                rating
        );
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
