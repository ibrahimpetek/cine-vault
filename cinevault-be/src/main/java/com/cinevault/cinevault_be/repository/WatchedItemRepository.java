
package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.WatchedItem;
import com.cinevault.cinevault_be.enums.WatchStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface WatchedItemRepository extends JpaRepository<WatchedItem, Long> {

    List<WatchedItem> findByUser_IdAndDeletedFalse(Long userId);

    List<WatchedItem> findByUser_IdAndStatusAndDeletedFalse(Long userId, WatchStatus status);

    Optional<WatchedItem> findByUser_IdAndMovie_IdAndDeletedFalse(Long userId, Long movieId);
    
    boolean existsByUser_IdAndMovie_IdAndDeletedFalse(Long userId, Long movieId);
}