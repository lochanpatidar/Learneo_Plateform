
package com.learneo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.UserBlock;

public interface UserBlockRepository extends JpaRepository<UserBlock, Long> {

    List<UserBlock> findByBlockerIdOrderByCreatedAtDesc(Long blockerId);

    Optional<UserBlock> findByBlockerIdAndBlockedUserId(
            Long blockerId, Long blockedUserId);

    boolean existsByBlockerIdAndBlockedUserId(
            Long blockerId, Long blockedUserId);
}
