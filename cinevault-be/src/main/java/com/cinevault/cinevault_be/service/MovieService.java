package com.cinevault.cinevault_be.service;

import com.cinevault.cinevault_be.dtos.request.MovieRequest;
import com.cinevault.cinevault_be.dtos.response.MovieResponse;

import java.util.List;

public interface MovieService {

    MovieResponse create(MovieRequest request);

    MovieResponse getById(Long id);

    List<MovieResponse> getAll();

    List<MovieResponse> getByGenreId(Long genreId);

    MovieResponse update(Long id, MovieRequest request);

    void delete(Long id);
}