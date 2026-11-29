
package com.cinevault.cinevault_be.mapper;

import com.cinevault.cinevault_be.dtos.request.GenreRequest;
import com.cinevault.cinevault_be.dtos.response.GenreResponse;
import com.cinevault.cinevault_be.entity.Genre;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class GenreMapper {

    public Genre toEntity(GenreRequest request) {
        if (request == null) {
            return null;
        }

        Genre genre = new Genre();
        genre.setName(request.getName());
        genre.setSlug(request.getSlug());
        return genre;
    }

    public void updateEntity(Genre genre, GenreRequest request) {
        if (genre == null || request == null) {
            return;
        }

        genre.setName(request.getName());
        genre.setSlug(request.getSlug());
    }

    public GenreResponse toResponse(Genre genre) {
        if (genre == null) {
            return null;
        }

        return GenreResponse.builder()
                .id(genre.getId())
                .name(genre.getName())
                .slug(genre.getSlug())
                .build();
    }

    public Set<GenreResponse> toResponseSet(Set<Genre> genres) {
        if (genres == null || genres.isEmpty()) {
            return Collections.emptySet();
        }

        return genres.stream()
                .filter(genre -> !genre.isDeleted())
                .map(this::toResponse)
                .collect(Collectors.toSet());
    }
}