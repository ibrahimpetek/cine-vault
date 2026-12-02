
package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.request.TmdbLibraryRequest;
import com.cinevault.cinevault_be.dtos.request.WatchedItemRequest;
import com.cinevault.cinevault_be.dtos.response.WatchedItemResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TmdbLibraryService {

    private final TmdbService tmdbService;
    private final MovieImportService movieImportService;
    private final LibraryService libraryService;

    public WatchedItemResponse addToLibrary(String usernameOrEmail, TmdbLibraryRequest request) {
        long tmdbId = request.getTmdbId();

        Long movieId = movieImportService.findAndReviveMovieId(tmdbId)
                .orElseGet(() -> movieImportService.importMovie(tmdbService.getMovie(tmdbId)));

        WatchedItemRequest item = new WatchedItemRequest();
        item.setMovieId(movieId);
        item.setStatus(request.getStatus());
        item.setMyRating(request.getMyRating());
        item.setReview(request.getReview());

        return libraryService.upsertItem(usernameOrEmail, item);
    }
}