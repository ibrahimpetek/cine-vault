
package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.response.TmdbMovieDetailResponse;
import com.cinevault.cinevault_be.entity.Genre;
import com.cinevault.cinevault_be.entity.Movie;
import com.cinevault.cinevault_be.exceptions.BusinessRuleException;
import com.cinevault.cinevault_be.repository.GenreRepository;
import com.cinevault.cinevault_be.repository.MovieRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional
public class MovieImportService {

    private static final int MAX_TITLE = 200;
    private static final int MAX_GENRE_NAME = 50;
    private static final int MAX_GENRE_SLUG = 60;
    private static final int MAX_SLUG_TRIES = 20;

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;

    public Optional<Long> findAndReviveMovieId(long tmdbId) {
        return movieRepository.findByTmdbId(tmdbId).map(movie -> {
            if (movie.isDeleted()) {
                movie.setDeleted(false);
            }
            return movie.getId();
        });
    }

    public Long importMovie(TmdbMovieDetailResponse detail) {
        Optional<Long> existing = findAndReviveMovieId(detail.tmdbId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Movie movie = new Movie();
        movie.setTmdbId(detail.tmdbId());
        movie.setTitle(truncate(firstText(detail.title(), detail.originalTitle(), "Adsız film"), MAX_TITLE));
        movie.setDescription(hasText(detail.overview()) ? detail.overview() : null);
        movie.setReleaseDate(parseDate(detail.releaseDate()));
        movie.setDurationMinutes(detail.runtimeMinutes());
        movie.setPosterUrl(detail.posterUrl());
        movie.setTrailerUrl(detail.trailerUrl());
        movie.setGenres(resolveGenres(detail.genres()));

        return movieRepository.save(movie).getId();
    }

    private Set<Genre> resolveGenres(List<String> names) {
        Set<Genre> result = new HashSet<>();
        if (names == null) {
            return result;
        }
        for (String raw : names) {
            String name = truncate(raw == null ? null : raw.trim(), MAX_GENRE_NAME);
            if (hasText(name)) {
                result.add(findOrCreateGenre(name));
            }
        }
        return result;
    }

    private Genre findOrCreateGenre(String name) {
        Optional<Genre> existing = genreRepository.findByNameIgnoreCase(name);
        if (existing.isPresent()) {
            Genre genre = existing.get();
            if (genre.isDeleted()) {
                genre.setDeleted(false);
            }
            return genre;
        }

        Genre genre = new Genre();
        genre.setName(name);
        genre.setSlug(uniqueSlug(name));
        return genreRepository.save(genre);
    }

    private String uniqueSlug(String name) {
        String base = slugify(name);
        String candidate = base;
        int counter = 2;

        while (genreRepository.findBySlug(candidate).isPresent()) {
            if (counter > MAX_SLUG_TRIES) {
                throw new BusinessRuleException("Tür adresi üretilemedi: " + name);
            }
            String suffix = "-" + counter++;
            candidate = truncate(base, MAX_GENRE_SLUG - suffix.length()) + suffix;
        }
        return candidate;
    }

    private String slugify(String text) {
        String lower = text.toLowerCase(Locale.forLanguageTag("tr-TR"))
                .replace('ı', 'i')
                .replace('ş', 's')
                .replace('ğ', 'g')
                .replace('ü', 'u')
                .replace('ö', 'o')
                .replace('ç', 'c');
        String slug = lower.replaceAll("[^a-z0-9]+", "-").replaceAll("^-+|-+$", "");
        if (slug.isEmpty()) {
            slug = "tur";
        }
        return truncate(slug, MAX_GENRE_SLUG);
    }

    private LocalDate parseDate(String value) {
        if (!hasText(value)) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    private String firstText(String... values) {
        for (String value : values) {
            if (hasText(value)) {
                return value;
            }
        }
        return null;
    }

    private String truncate(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}