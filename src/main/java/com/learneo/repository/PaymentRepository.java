
package com.learneo.repository;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.learneo.entity.Payment;

public interface PaymentRepository
        extends JpaRepository<Payment, Long> {

    List<Payment> findByPayerIdOrderByCreatedAtDesc(Long payerId);

    List<Payment> findByReceiverIdOrderByCreatedAtDesc(Long receiverId);

    List<Payment> findBySessionId(Long sessionId);

    boolean existsBySessionId(Long sessionId);

    List<Payment> findByStatusOrderByCreatedAtDesc(String status);

    long countByStatus(String status);

    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = :status")
    BigDecimal sumAmountByStatus(@Param("status") String status);
}
