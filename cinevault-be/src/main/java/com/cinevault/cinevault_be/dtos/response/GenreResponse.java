package com.cinevault.cinevault_be.dtos.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class GenreResponse {

    private final Long id;
    private final String name;
    private final String slug;
    
}
