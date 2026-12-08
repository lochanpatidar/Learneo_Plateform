
package com.learneo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.learneo.entity.PriceNegotiation;

public interface PriceNegotiationRepository
        extends JpaRepository<PriceNegotiation, Long> {

    List<PriceNegotiation> findByLearningRequestIdOrderByCreatedAtAsc(
            Long requestId);

    Optional<PriceNegotiation>
    findFirstByLearningRequestIdAndStatusOrderByCreatedAtDesc(
            Long requestId, String status);
}
