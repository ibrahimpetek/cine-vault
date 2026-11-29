package com.cinevault.cinevault_be.dtos.request;

import com.cinevault.cinevault_be.enums.WatchStatus;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class WatchedItemRequest {
    
    @NotNull(message = "Film ID boş olamaz")
    private Long movieId;

    @NotNull(message = "İzleme durumu boş olamaz")
    private WatchStatus status;

    @DecimalMin(value = "0.0", message = "Puan en az 0.0 olabilir")
    @DecimalMax(value = "10.0", message = "Puan en fazla 10.0 olabilir")
    private Double myRating;

    @Size(max = 2000, message = "Yorum en fazla 2000 karakter olabilir")
    private String review;
}
