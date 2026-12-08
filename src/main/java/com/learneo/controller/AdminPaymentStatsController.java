
package com.learneo.controller;

import org.springframework.web.bind.annotation.*;

import com.learneo.dto.AdminPaymentStatsResponse;
import com.learneo.service.AdminPaymentStatsService;

@RestController
@RequestMapping("/api/admin/payments")
public class AdminPaymentStatsController {

    private final AdminPaymentStatsService paymentStatsService;

    public AdminPaymentStatsController(
            AdminPaymentStatsService paymentStatsService) {
        this.paymentStatsService = paymentStatsService;
    }

    @GetMapping("/statistics")
    public AdminPaymentStatsResponse getPaymentStatistics() {

        return paymentStatsService.getPaymentStatistics();
    }
}
