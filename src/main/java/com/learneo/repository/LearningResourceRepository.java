
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.LearningResource;

public interface LearningResourceRepository extends JpaRepository<LearningResource, Long> {

    List<LearningResource> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<LearningResource> findBySessionIdOrderByCreatedAtDesc(Long sessionId);
}
