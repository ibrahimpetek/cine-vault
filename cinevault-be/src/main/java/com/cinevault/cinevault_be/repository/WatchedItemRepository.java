package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.WatchedItem;
import com.cinevault.cinevault_be.enums.WatchStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WatchedItemRepository extends JpaRepository<WatchedItem, Long> {

    @EntityGraph(attributePaths = {"movie", "movie.genres"})
    List<WatchedItem> findByUser_IdAndDeletedFalse(Long userId);

    @EntityGraph(attributePaths = {"movie", "movie.genres"})
    List<WatchedItem> findByUser_IdAndStatusAndDeletedFalse(Long userId, WatchStatus status);

    @EntityGraph(attributePaths = {"movie", "movie.genres"})
    Optional<WatchedItem> findByIdAndUser_IdAndDeletedFalse(Long id, Long userId);

    Optional<WatchedItem> findByUser_IdAndMovie_Id(Long userId, Long movieId);

    @Query("""
            select avg(w.myRating)
            from WatchedItem w
            where w.movie.id = :movieId
              and w.deleted = false
              and w.myRating is not null
            """)
    Double findAverageRatingByMovieId(@Param("movieId") Long movieId);
}