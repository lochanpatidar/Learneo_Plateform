
package com.learneo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.Favorite;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Favorite> findByUserIdAndFavoriteUserId(
            Long userId, Long favoriteUserId);

    boolean existsByUserIdAndFavoriteUserId(
            Long userId, Long favoriteUserId);
}
