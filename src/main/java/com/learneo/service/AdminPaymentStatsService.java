
package com.learneo.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.learneo.dto.AdminPaymentStatsResponse;
import com.learneo.repository.PaymentRepository;

@Service
public class AdminPaymentStatsService {

    private final PaymentRepository paymentRepository;

    public AdminPaymentStatsService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public AdminPaymentStatsResponse getPaymentStatistics() {

        AdminPaymentStatsResponse response =
                new AdminPaymentStatsResponse();

        response.setTotalPayments(paymentRepository.count());

        response.setSuccessfulPayments(
                paymentRepository.countByStatus("SUCCESS"));

        response.setPendingPayments(
                paymentRepository.countByStatus("PENDING"));

        response.setFailedPayments(
                paymentRepository.countByStatus("FAILED"));

        BigDecimal totalAmount =
                paymentRepository.sumAmountByStatus("SUCCESS");

        response.setTotalSuccessfulAmount(
                totalAmount == null ? BigDecimal.ZERO : totalAmount);

        return response;
    }
}
