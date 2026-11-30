package com.cinevault.cinevault_be.service.impl;

import com.cinevault.cinevault_be.dtos.request.GenreRequest;
import com.cinevault.cinevault_be.dtos.response.GenreResponse;
import com.cinevault.cinevault_be.entity.Genre;
import com.cinevault.cinevault_be.exceptions.DuplicateResourceException;
import com.cinevault.cinevault_be.exceptions.ResourceNotFoundException;
import com.cinevault.cinevault_be.mapper.GenreMapper;
import com.cinevault.cinevault_be.repository.GenreRepository;
import com.cinevault.cinevault_be.service.GenreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class GenreServiceImpl implements GenreService {

    private final GenreRepository genreRepository;
    private final GenreMapper genreMapper;

    @Override
    @Transactional
    public GenreResponse create(GenreRequest request) {
        Genre byName = genreRepository.findByNameIgnoreCase(request.getName()).orElse(null);
        Genre bySlug = genreRepository.findBySlug(request.getSlug()).orElse(null);

        boolean activeConflict = (byName != null && !byName.isDeleted())
                || (bySlug != null && !bySlug.isDeleted());
        if (activeConflict) {
            throw new DuplicateResourceException("Bu tür adı veya slug zaten mevcut");
        }

        if (byName != null && bySlug != null && !byName.getId().equals(bySlug.getId())) {
            throw new DuplicateResourceException("Bu tür adı ve slug farklı silinmiş kayıtlarla çakışıyor");
        }

        Genre existingDeleted = byName != null ? byName : bySlug;
        if (existingDeleted != null) {
            existingDeleted.setDeleted(false);
            genreMapper.updateEntity(existingDeleted, request);
            return genreMapper.toResponse(genreRepository.save(existingDeleted));
        }

        Genre genre = genreMapper.toEntity(request);
        Genre saved = genreRepository.save(genre);
        return genreMapper.toResponse(saved);
    }

    @Override
    public GenreResponse getById(Long id) {
        Genre genre = findActiveGenre(id);
        return genreMapper.toResponse(genre);
    }

    @Override
    public List<GenreResponse> getAll() {
        return genreRepository.findAllByDeletedFalse().stream()
                .map(genreMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public GenreResponse update(Long id, GenreRequest request) {
        Genre genre = findActiveGenre(id);

        boolean nameTaken = genreRepository.findByNameIgnoreCase(request.getName())
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        boolean slugTaken = genreRepository.findBySlug(request.getSlug())
                .filter(existing -> !existing.getId().equals(id))
                .isPresent();

        if (nameTaken || slugTaken) {
            throw new DuplicateResourceException("Bu tür adı veya slug başka bir kayıt tarafından kullanılıyor");
        }

        genreMapper.updateEntity(genre, request);
        Genre updated = genreRepository.save(genre);
        return genreMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Genre genre = findActiveGenre(id);
        genre.setDeleted(true);
        genreRepository.save(genre);
    }

    private Genre findActiveGenre(Long id) {
        return genreRepository.findById(id)
                .filter(genre -> !genre.isDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Tür bulunamadı: id=" + id));
    }
}