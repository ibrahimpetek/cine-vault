package com.cinevault.cinevault_be.dtos.request;

import java.time.LocalDate;
import java.util.Set;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MovieRequest {

    @NotBlank(message = "Film adı boş olamaz")
    @Size(max = 200, message = "Film adı en fazla 200 karakter olabilir")
    private String title;

    private String description;

    private LocalDate releaseDate;

    @Positive(message = "Süre pozitif bir değer olmalıdır")
    private Integer durationMinutes;

    private String posterUrl;

    private String trailerUrl;

    private Set<Long> genreIds;
    
}
