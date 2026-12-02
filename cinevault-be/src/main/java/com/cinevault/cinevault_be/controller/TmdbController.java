package com.cinevault.cinevault_be.controller;

import com.cinevault.cinevault_be.dtos.response.TmdbMovieDetailResponse;
import com.cinevault.cinevault_be.dtos.response.TmdbSearchResponse;
import com.cinevault.cinevault_be.service.TmdbService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tmdb")
@RequiredArgsConstructor
public class TmdbController {

    private final TmdbService tmdbService;

    @GetMapping("/search")
    public ResponseEntity<TmdbSearchResponse> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbService.search(query, page));
    }

    @GetMapping("/popular")
    public ResponseEntity<TmdbSearchResponse> popular(
            @RequestParam(defaultValue = "1") int page
    ) {
        return ResponseEntity.ok(tmdbService.popular(page));
    }

    @GetMapping("/movies/{tmdbId}")
    public ResponseEntity<TmdbMovieDetailResponse> getMovie(@PathVariable long tmdbId) {
        return ResponseEntity.ok(tmdbService.getMovie(tmdbId));
    }
}