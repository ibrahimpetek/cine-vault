package com.cinevault.cinevault_be.mapper;

import com.cinevault.cinevault_be.dtos.request.WatchedItemRequest;
import com.cinevault.cinevault_be.dtos.response.WatchedItemResponse;
import com.cinevault.cinevault_be.entity.Movie;
import com.cinevault.cinevault_be.entity.User;
import com.cinevault.cinevault_be.entity.WatchedItem;
import org.springframework.stereotype.Component;

@Component
public class WatchedItemMapper {

    private final MovieMapper movieMapper;

    public WatchedItemMapper(MovieMapper movieMapper) {
        this.movieMapper = movieMapper;
    }

    public WatchedItem toEntity(WatchedItemRequest request, User user, Movie movie) {
        if (request == null) {
            return null;
        }

        WatchedItem item = new WatchedItem();
        item.setUser(user);
        item.setMovie(movie);
        item.setStatus(request.getStatus());
        item.setMyRating(request.getMyRating());
        item.setReview(request.getReview());
        return item;
    }

    public void updateEntity(WatchedItem item, WatchedItemRequest request) {
        if (item == null || request == null) {
            return;
        }

        if (request.getStatus() != null) {
            item.setStatus(request.getStatus());
        }
        item.setMyRating(request.getMyRating());
        item.setReview(request.getReview());
    }

    public WatchedItemResponse toResponse(WatchedItem item) {
        if (item == null) {
            return null;
        }

        Long userId = item.getUser() != null ? item.getUser().getId() : null;

        return WatchedItemResponse.builder()
                .id(item.getId())
                .userId(userId)
                .movie(movieMapper.toResponse(item.getMovie()))
                .status(item.getStatus())
                .myRating(item.getMyRating())
                .review(item.getReview())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .build();
    }
}