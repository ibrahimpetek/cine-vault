package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.Movie;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    @EntityGraph(attributePaths = "genres")
    List<Movie> findAllByDeletedFalse();

    @EntityGraph(attributePaths = "genres")
    @Query("""
            select m from Movie m
            where m.deleted = false
              and exists (select 1 from m.genres g where g.id = :genreId)
            """)
    List<Movie> findActiveByGenreId(@Param("genreId") Long genreId);

    Optional<Movie> findByTmdbId(Long tmdbId);
}