package com.cinevault.cinevault_be.controller;

import com.cinevault.cinevault_be.dtos.request.TmdbLibraryRequest;
import com.cinevault.cinevault_be.dtos.request.WatchedItemRequest;
import com.cinevault.cinevault_be.dtos.response.WatchedItemResponse;
import com.cinevault.cinevault_be.enums.WatchStatus;
import com.cinevault.cinevault_be.service.LibraryService;
import com.cinevault.cinevault_be.service.TmdbLibraryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;
    private final TmdbLibraryService tmdbLibraryService;

    @PostMapping
    public ResponseEntity<WatchedItemResponse> upsertItem(
            Principal principal,
            @Valid @RequestBody WatchedItemRequest request
    ) {
        WatchedItemResponse response = libraryService.upsertItem(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/tmdb")
    public ResponseEntity<WatchedItemResponse> addTmdbItem(
            Principal principal,
            @Valid @RequestBody TmdbLibraryRequest request
    ) {
        WatchedItemResponse response = tmdbLibraryService.addToLibrary(principal.getName(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<WatchedItemResponse>> getUserLibrary(
            Principal principal,
            @RequestParam(required = false) WatchStatus status
    ) {
        return ResponseEntity.ok(libraryService.getUserLibrary(principal.getName(), status));
    }

    @GetMapping("/{itemId}")
    public ResponseEntity<WatchedItemResponse> getItemById(
            Principal principal,
            @PathVariable Long itemId
    ) {
        return ResponseEntity.ok(libraryService.getItemById(principal.getName(), itemId));
    }

    @DeleteMapping("/{itemId}")
    public ResponseEntity<Void> removeItem(
            Principal principal,
            @PathVariable Long itemId
    ) {
        libraryService.removeItem(principal.getName(), itemId);
        return ResponseEntity.noContent().build();
    }
}