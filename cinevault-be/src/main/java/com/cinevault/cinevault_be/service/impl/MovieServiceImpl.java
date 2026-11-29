package com.cinevault.cinevault_be.service.impl;

import com.cinevault.cinevault_be.dtos.request.MovieRequest;
import com.cinevault.cinevault_be.dtos.response.MovieResponse;
import com.cinevault.cinevault_be.entity.Genre;
import com.cinevault.cinevault_be.entity.Movie;
import com.cinevault.cinevault_be.exceptions.ResourceNotFoundException;
import com.cinevault.cinevault_be.mapper.MovieMapper;
import com.cinevault.cinevault_be.repository.GenreRepository;
import com.cinevault.cinevault_be.repository.MovieRepository;
import com.cinevault.cinevault_be.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MovieServiceImpl implements MovieService {

    private final MovieRepository movieRepository;
    private final GenreRepository genreRepository;
    private final MovieMapper movieMapper;

    @Override
    @Transactional
    public MovieResponse create(MovieRequest request) {
        Set<Genre> genres = resolveGenres(request.getGenreIds());
        Movie movie = movieMapper.toEntity(request, genres);
        Movie saved = movieRepository.save(movie);
        return movieMapper.toResponse(saved);
    }

    @Override
    public MovieResponse getById(Long id) {
        Movie movie = findActiveMovie(id);
        return movieMapper.toResponse(movie);
    }

    @Override
    public List<MovieResponse> getAll() {
        return movieRepository.findAllByDeletedFalse().stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    @Override
    public List<MovieResponse> getByGenreId(Long genreId) {
        return movieRepository.findByGenres_IdAndDeletedFalse(genreId).stream()
                .map(movieMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public MovieResponse update(Long id, MovieRequest request) {
        Movie movie = findActiveMovie(id);
        Set<Genre> genres = request.getGenreIds() != null
                ? resolveGenres(request.getGenreIds())
                : movie.getGenres();

        movieMapper.updateEntity(movie, request, genres);
        Movie updated = movieRepository.save(movie);
        return movieMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Movie movie = findActiveMovie(id);
        movie.setDeleted(true);
        movieRepository.save(movie);
    }

    private Movie findActiveMovie(Long id) {
        return movieRepository.findById(id)
                .filter(movie -> !movie.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Film bulunamadı: id=" + id));
    }

    private Set<Genre> resolveGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return Collections.emptySet();
        }

        List<Genre> found = genreRepository.findAllById(genreIds).stream()
                .filter(genre -> !genre.isDeleted())
                .toList();

        if (found.size() != genreIds.size()) {
            throw new ResourceNotFoundException("Bir veya daha fazla tür bulunamadı");
        }
        return new HashSet<>(found);
    }
}