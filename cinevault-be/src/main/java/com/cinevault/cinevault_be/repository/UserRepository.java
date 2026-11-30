package com.cinevault.cinevault_be.repository;

import com.cinevault.cinevault_be.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByResetToken(String resetToken);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);

    default Optional<User> findActiveByIdentifier(String identifier) {
        return findByUsername(identifier)
                .filter(user -> !user.isDeleted())
                .or(() -> findByEmail(identifier).filter(user -> !user.isDeleted()));
    }
}