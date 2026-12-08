
package com.learneo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.PaymentDTO;
import com.learneo.dto.PaymentResponse;
import com.learneo.service.PaymentService;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> createPayment(
            @RequestBody PaymentDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.status(HttpStatus.CREATED).body(
                paymentService.createPayment(
                        dto, userDetails.getUsername()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PaymentResponse> updatePaymentStatus(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String transactionId,
            @AuthenticationPrincipal UserDetails userDetails) {

        boolean isAdmin = userDetails.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "Only admin can update payment status");
        }

        return ResponseEntity.ok(
                paymentService.updatePaymentStatus(
                        id, status, transactionId));
    }

    @GetMapping("/payer/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPayerPayments(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                paymentService.getPayerPayments(
                        userId, userDetails.getUsername()));
    }

    @GetMapping("/receiver/{userId}")
    public ResponseEntity<List<PaymentResponse>> getReceiverPayments(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                paymentService.getReceiverPayments(
                        userId, userDetails.getUsername()));
    }

    @GetMapping("/earnings/{userId}")
    public ResponseEntity<BigDecimal> getTotalEarnings(
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(
                paymentService.getTotalEarnings(
                        userId, userDetails.getUsername()));
    }
}
