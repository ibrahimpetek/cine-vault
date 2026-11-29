package com.cinevault.cinevault_be.dtos.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
public class GenreRequest {

    @NotBlank(message = "Tür adı boş olamaz")
    @Size(max = 50, message = "Tür adı en fazla 50 karakter olabilir")
    private String name;

    @NotBlank(message = "Slug boş olamaz")
    @Size(max = 60, message = "Slug en fazla 60 karakter olabilir")
    private String slug;
}
