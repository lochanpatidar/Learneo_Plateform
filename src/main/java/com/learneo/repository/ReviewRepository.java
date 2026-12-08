
package com.learneo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.Review;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Kisi user ko mile saare reviews
    List<Review> findByRevieweeIdOrderByCreatedAtDesc(Long revieweeId);

    // Kisi user ke diye hue reviews
    List<Review> findByReviewerIdOrderByCreatedAtDesc(Long reviewerId);

    // Ek session mein user ka review check karna
    boolean existsBySessionIdAndReviewerId(Long sessionId, Long reviewerId);

    // User ki average rating calculate karna
    List<Review> findByRevieweeId(Long revieweeId);
}
