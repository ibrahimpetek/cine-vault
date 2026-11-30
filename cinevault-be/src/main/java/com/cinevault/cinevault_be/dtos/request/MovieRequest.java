package com.cinevault.cinevault_be.dtos.request;

import java.time.LocalDate;
import java.util.Set;

import org.hibernate.validator.constraints.URL;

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

    @Size(max = 5000, message = "Açıklama en fazla 5000 karakter olabilir")
    private String description;

    private LocalDate releaseDate;

    @Positive(message = "Süre pozitif bir değer olmalıdır")
    private Integer durationMinutes;

    @URL(regexp = "^https?://.*", message = "Poster adresi http veya https ile başlayan geçerli bir URL olmalıdır")
    @Size(max = 255, message = "Poster adresi en fazla 255 karakter olabilir")
    private String posterUrl;

    @URL(regexp = "^https?://.*", message = "Fragman adresi http veya https ile başlayan geçerli bir URL olmalıdır")
    @Size(max = 255, message = "Fragman adresi en fazla 255 karakter olabilir")
    private String trailerUrl;

    private Set<Long> genreIds;
    
}