
package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.client.TmdbClient;
import com.cinevault.cinevault_be.config.TmdbProperties;
import com.cinevault.cinevault_be.dtos.response.TmdbMovieDetailResponse;
import com.cinevault.cinevault_be.dtos.response.TmdbSearchResponse;
import com.cinevault.cinevault_be.dtos.response.TmdbSearchResponse.TmdbMovie;
import com.cinevault.cinevault_be.exceptions.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TmdbService {

    private static final int MAX_QUERY_LENGTH = 100;
    private static final int MAX_PAGE = 500;
    private static final String YOUTUBE_WATCH_URL = "https://www.youtube.com/watch?v=";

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
        validatePage(page);

        return toPage(tmdbClient.searchMovies(text, page), page);
    }

    public TmdbSearchResponse popular(int page) {
        validatePage(page);
        return toPage(tmdbClient.getPopular(page), page);
    }

    public TmdbMovieDetailResponse getMovie(long tmdbId) {
        if (tmdbId <= 0) {
            throw new BusinessRuleException("Geçersiz film numarası");
        }

        TmdbClient.DetailPayload detail = tmdbClient.getMovie(tmdbId);

        List<String> genres = detail.genres() == null ? List.of() : detail.genres().stream()
                .map(TmdbClient.GenrePayload::name)
                .filter(this::hasText)
                .toList();

        Integer runtime = detail.runtime() != null && detail.runtime() > 0 ? detail.runtime() : null;

        return new TmdbMovieDetailResponse(
                detail.id() != null ? detail.id() : tmdbId,
                detail.title(),
                detail.originalTitle(),
                hasText(detail.tagline()) ? detail.tagline() : null,
                detail.overview(),
                hasText(detail.releaseDate()) ? detail.releaseDate() : null,
                runtime,
                imageUrl(properties.getImageBaseUrl(), detail.posterPath()),
                imageUrl(properties.getBackdropBaseUrl(), detail.backdropPath()),
                roundRating(detail.voteAverage()),
                detail.voteCount() != null ? detail.voteCount() : 0,
                genres,
                findTrailerUrl(detail.videos())
        );
    }

    private void validatePage(int page) {
        if (page < 1 || page > MAX_PAGE) {
            throw new BusinessRuleException("Sayfa numarası 1-" + MAX_PAGE + " arasında olmalıdır");
        }
    }

    private TmdbSearchResponse toPage(TmdbClient.SearchPayload payload, int requestedPage) {
        List<TmdbClient.MoviePayload> rawResults = payload.results() != null ? payload.results() : List.of();
        List<TmdbMovie> movies = rawResults.stream()
                .filter(movie -> movie.id() != null)
                .map(this::toMovie)
                .toList();

        return new TmdbSearchResponse(
                payload.page() != null ? payload.page() : requestedPage,
                payload.totalPages() != null ? payload.totalPages() : 0,
                payload.totalResults() != null ? payload.totalResults() : 0L,
                movies
        );
    }

    private TmdbMovie toMovie(TmdbClient.MoviePayload movie) {
        return new TmdbMovie(
                movie.id(),
                movie.title(),
                movie.originalTitle(),
                movie.overview(),
                hasText(movie.releaseDate()) ? movie.releaseDate() : null,
                imageUrl(properties.getImageBaseUrl(), movie.posterPath()),
                roundRating(movie.voteAverage())
        );
    }

    private String findTrailerUrl(TmdbClient.VideosPayload videos) {
        if (videos == null || videos.results() == null) {
            return null;
        }
        return videos.results().stream()
                .filter(video -> video.key() != null
                        && video.key().matches("[A-Za-z0-9_-]{5,20}")
                        && "YouTube".equalsIgnoreCase(video.site())
                        && "Trailer".equalsIgnoreCase(video.type()))
                .sorted(Comparator.comparing((TmdbClient.VideoPayload video) -> !Boolean.TRUE.equals(video.official())))
                .findFirst()
                .map(video -> YOUTUBE_WATCH_URL + video.key())
                .orElse(null);
    }

    private String imageUrl(String baseUrl, String path) {
        return hasText(path) ? baseUrl + path : null;
    }

    private double roundRating(Double value) {
        return value != null ? Math.round(value * 10) / 10.0 : 0.0;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}