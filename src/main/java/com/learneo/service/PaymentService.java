
package com.learneo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.PaymentDTO;
import com.learneo.dto.PaymentResponse;
import com.learneo.entity.LearningRequest;
import com.learneo.entity.Payment;
import com.learneo.entity.PriceNegotiation;
import com.learneo.entity.Session;
import com.learneo.entity.User;
import com.learneo.exception.ResourceAlreadyExistsException;
import com.learneo.repository.PaymentRepository;
import com.learneo.repository.PriceNegotiationRepository;
import com.learneo.repository.SessionRepository;
import com.learneo.repository.UserRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final PriceNegotiationRepository negotiationRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            SessionRepository sessionRepository,
            UserRepository userRepository,
            PriceNegotiationRepository negotiationRepository) {

        this.paymentRepository = paymentRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.negotiationRepository = negotiationRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    private void checkAdmin() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        boolean isAdmin = authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority()));

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "Only admin can update payment status");
        }
    }

    // Create payment using the accepted negotiation price.
    @Transactional
    public PaymentResponse createPayment(
            PaymentDTO dto, String authenticatedEmail) {

        if (dto == null || dto.getSessionId() == null) {
            throw new IllegalArgumentException(
                    "Session ID is required");
        }

        User authenticatedUser =
                getAuthenticatedUser(authenticatedEmail);

        // Payer must be the logged-in user.
        if (dto.getPayerId() != null
                && !authenticatedUser.getId().equals(dto.getPayerId())) {

            throw new AccessDeniedException(
                    "You can only make payment as yourself");
        }

        Session session = sessionRepository.findById(dto.getSessionId())
                .orElseThrow(() ->
                        new RuntimeException("Session not found"));

        if (!"CONFIRMED".equals(session.getStatus())
                && !"COMPLETED".equals(session.getStatus())) {

            throw new IllegalArgumentException(
                    "Payment is allowed only for confirmed or completed sessions");
        }

        LearningRequest request = session.getLearningRequest();

        if (request == null
                || !"ACCEPTED".equals(request.getStatus())) {

            throw new IllegalArgumentException(
                    "Learning request is not accepted");
        }

        // Authenticated user must be the session learner.
        if (!authenticatedUser.getId()
                .equals(session.getLearner().getId())) {

            throw new AccessDeniedException(
                    "Only the session learner can make payment");
        }

        User payer = session.getLearner();
        User receiver = session.getTeacher();

        // Receiver is derived from the session, not trusted from frontend.
        if (dto.getReceiverId() != null
                && !receiver.getId().equals(dto.getReceiverId())) {

            throw new IllegalArgumentException(
                    "Invalid payment receiver");
        }

        // Find the latest accepted negotiation for this request.
        PriceNegotiation acceptedOffer =
                negotiationRepository
                .findFirstByLearningRequestIdAndStatusOrderByCreatedAtDesc(
                        request.getId(), "ACCEPTED")
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No accepted price offer found"));

        BigDecimal agreedAmount = acceptedOffer.getOfferedPrice();

        if (agreedAmount == null
                || agreedAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Invalid accepted negotiation amount");
        }

        // If frontend sends amount, it must match the accepted price.
        if (dto.getAmount() != null
                && dto.getAmount().compareTo(agreedAmount) != 0) {

            throw new IllegalArgumentException(
                    "Payment amount does not match the accepted price");
        }

        if (dto.getPaymentMethod() == null
                || dto.getPaymentMethod().isBlank()
                || dto.getPaymentMethod().trim().length() > 50) {

            throw new IllegalArgumentException(
                    "Valid payment method is required (maximum 50 characters)");
        }

        if (paymentRepository.existsBySessionId(session.getId())) {
            throw new ResourceAlreadyExistsException(
                    "Payment already exists for this session");
        }

        Payment payment = new Payment();

        payment.setSession(session);
        payment.setPayer(payer);
        payment.setReceiver(receiver);
        payment.setAmount(agreedAmount);
        payment.setPaymentMethod(dto.getPaymentMethod().trim());
        payment.setStatus("PENDING");

        Payment savedPayment = paymentRepository.save(payment);

        return convertToResponse(savedPayment);
    }

    // Only ADMIN can update payment status.
    @Transactional
    public PaymentResponse updatePaymentStatus(
            Long paymentId,
            String status,
            String transactionId) {

        checkAdmin();

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new RuntimeException("Payment not found"));

        String normalizedStatus = status == null
                ? ""
                : status.toUpperCase(Locale.ROOT).trim();

        String currentStatus = payment.getStatus();

        boolean validTransition =
                ("PENDING".equals(currentStatus)
                        && ("SUCCESS".equals(normalizedStatus)
                        || "FAILED".equals(normalizedStatus)))
                || ("SUCCESS".equals(currentStatus)
                        && "REFUNDED".equals(normalizedStatus));

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid payment status transition");
        }

        if (transactionId != null && !transactionId.isBlank()) {
            payment.setTransactionId(transactionId.trim());
        }

        payment.setStatus(normalizedStatus);

        Payment updatedPayment = paymentRepository.save(payment);

        return convertToResponse(updatedPayment);
    }

    // Payer can view only their own payments.
    public List<PaymentResponse> getPayerPayments(
            Long payerId, String email) {

        User user = getAuthenticatedUser(email);

        if (payerId == null || !user.getId().equals(payerId)) {
            throw new AccessDeniedException(
                    "You can only view your own payments");
        }

        return paymentRepository
                .findByPayerIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Receiver can view only their own received payments.
    public List<PaymentResponse> getReceiverPayments(
            Long receiverId, String email) {

        User user = getAuthenticatedUser(email);

        if (receiverId == null || !user.getId().equals(receiverId)) {
            throw new AccessDeniedException(
                    "You can only view your own received payments");
        }

        return paymentRepository
                .findByReceiverIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // Receiver can view only their own successful earnings.
    public BigDecimal getTotalEarnings(
            Long receiverId, String email) {

        User user = getAuthenticatedUser(email);

        if (receiverId == null || !user.getId().equals(receiverId)) {
            throw new AccessDeniedException(
                    "You can only view your own earnings");
        }

        

        // Sum only this receiver's successful payments.
        List<Payment> payments =
                paymentRepository
                .findByReceiverIdOrderByCreatedAtDesc(user.getId());

        return payments.stream()
                .filter(payment ->
                        "SUCCESS".equals(payment.getStatus()))
                .map(Payment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private PaymentResponse convertToResponse(Payment payment) {

        PaymentResponse response = new PaymentResponse();

        response.setId(payment.getId());
        response.setSessionId(payment.getSession().getId());

        response.setPayerId(payment.getPayer().getId());
        response.setPayerName(payment.getPayer().getName());

        response.setReceiverId(payment.getReceiver().getId());
        response.setReceiverName(payment.getReceiver().getName());

        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setTransactionId(payment.getTransactionId());
        response.setStatus(payment.getStatus());
        response.setCreatedAt(payment.getCreatedAt());

        return response;
    }
}
