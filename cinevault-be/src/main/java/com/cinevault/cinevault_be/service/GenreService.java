
package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.request.GenreRequest;
import com.cinevault.cinevault_be.dtos.response.GenreResponse;

import java.util.List;

public interface GenreService {

    GenreResponse create(GenreRequest request);

    GenreResponse getById(Long id);

    List<GenreResponse> getAll();

    GenreResponse update(Long id, GenreRequest request);

    void delete(Long id);
}