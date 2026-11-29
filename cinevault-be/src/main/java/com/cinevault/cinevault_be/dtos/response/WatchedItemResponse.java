package com.cinevault.cinevault_be.dtos.response;

import java.time.LocalDateTime;
import com.cinevault.cinevault_be.enums.WatchStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class WatchedItemResponse {

    private final Long id;
    private final Long userId;
    private final MovieResponse movie;
    private final WatchStatus status;
    private final Double myRating;
    private final String review;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    
}
