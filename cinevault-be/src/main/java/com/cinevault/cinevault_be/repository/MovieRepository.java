package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.Movie;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {

    List<Movie> findByTitleContainingIgnoreCaseAndDeletedFalse(String title);

    List<Movie> findAllByDeletedFalse();
    
    List<Movie> findByGenres_IdAndDeletedFalse(Long genreId);
}