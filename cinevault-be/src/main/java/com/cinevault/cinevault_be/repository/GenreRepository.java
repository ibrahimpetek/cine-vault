package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.Genre;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface GenreRepository extends JpaRepository<Genre, Long> {

    Optional<Genre> findByNameIgnoreCase(String name);

    Optional<Genre> findBySlug(String slug);

    List<Genre> findAllByDeletedFalse();

    boolean existsByNameIgnoreCase(String name);
    
    boolean existsBySlug(String slug);
}
