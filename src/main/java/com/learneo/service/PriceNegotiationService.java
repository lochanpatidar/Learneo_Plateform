
package com.learneo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.PriceNegotiationDTO;
import com.learneo.entity.LearningRequest;
import com.learneo.entity.Notification;
import com.learneo.entity.PriceNegotiation;
import com.learneo.entity.User;
import com.learneo.repository.LearningRequestRepository;
import com.learneo.repository.PriceNegotiationRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.NotificationRepository;
import com.learneo.exception.ResourceAlreadyExistsException;

@Service
public class PriceNegotiationService {

    private final PriceNegotiationRepository negotiationRepository;
    private final LearningRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public PriceNegotiationService(
            PriceNegotiationRepository negotiationRepository,
            LearningRequestRepository requestRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository) {

        this.negotiationRepository = negotiationRepository;
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Initial offer + notification
    @Transactional
    public PriceNegotiation createOffer(
            PriceNegotiationDTO dto, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (dto.getUserId() == null
                || !user.getId().equals(dto.getUserId())) {
            throw new AccessDeniedException(
                    "You can only create an offer for yourself");
        }

        LearningRequest request = getAcceptedRequest(dto.getRequestId());

        if (!user.getId().equals(request.getTeacher().getId())) {
            throw new AccessDeniedException(
                    "Only the teacher can create the initial offer");
        }

        validatePrice(dto.getOfferedPrice());

        if (!negotiationRepository
                .findByLearningRequestIdOrderByCreatedAtAsc(
                        request.getId()).isEmpty()) {

            throw new ResourceAlreadyExistsException(
                    "Initial offer already exists");
        }

        PriceNegotiation savedOffer = saveOffer(request, user, dto);

        sendNotification(
                request.getLearner(),
                "New Price Offer",
                user.getName() + " offered Rs. " + dto.getOfferedPrice(),
                "PRICE_OFFER",
                savedOffer.getId()
        );

        return savedOffer;
    }

    // Counter offer + notification
    @Transactional
    public PriceNegotiation counterOffer(
            Long negotiationId,
            PriceNegotiationDTO dto,
            String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        if (dto.getUserId() == null
                || !user.getId().equals(dto.getUserId())) {
            throw new AccessDeniedException(
                    "You can only create a counter offer for yourself");
        }

        PriceNegotiation previous =
                negotiationRepository.findById(negotiationId)
                        .orElseThrow(() ->
                                new RuntimeException("Offer not found"));

        LearningRequest request = previous.getLearningRequest();

        if (!isParticipant(request, user)) {
            throw new AccessDeniedException(
                    "You are not part of this learning request");
        }

        if (!"PENDING".equals(previous.getStatus())) {
            throw new IllegalArgumentException("Offer is not pending");
        }

        if (user.getId().equals(previous.getOfferedBy().getId())) {
            throw new IllegalArgumentException(
                    "You cannot counter your own offer");
        }

        validatePrice(dto.getOfferedPrice());

        previous.setStatus("COUNTERED");
        negotiationRepository.save(previous);

        PriceNegotiation savedOffer = saveOffer(request, user, dto);

        User receiver = getOtherParticipant(request, user);

        sendNotification(
                receiver,
                "New Counter Offer",
                user.getName() + " made a counter offer of Rs. "
                        + dto.getOfferedPrice(),
                "PRICE_COUNTER_OFFER",
                savedOffer.getId()
        );

        return savedOffer;
    }

    // Accept or reject offer + notification
    @Transactional
    public PriceNegotiation decideOffer(
            Long negotiationId,
            String decision,
            String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        PriceNegotiation offer =
                negotiationRepository.findById(negotiationId)
                        .orElseThrow(() ->
                                new RuntimeException("Offer not found"));

        LearningRequest request = offer.getLearningRequest();

        if (!isParticipant(request, user)) {
            throw new AccessDeniedException(
                    "You are not part of this learning request");
        }

        if (user.getId().equals(offer.getOfferedBy().getId())) {
            throw new IllegalArgumentException(
                    "You cannot decide your own offer");
        }

        if (!"PENDING".equals(offer.getStatus())) {
            throw new IllegalArgumentException("Offer is not pending");
        }

        String normalizedDecision = decision == null
                ? ""
                : decision.toUpperCase(Locale.ROOT);

        if (!"ACCEPTED".equals(normalizedDecision)
                && !"REJECTED".equals(normalizedDecision)) {
            throw new IllegalArgumentException(
                    "Decision must be ACCEPTED or REJECTED");
        }

        offer.setStatus(normalizedDecision);

        PriceNegotiation updatedOffer =
                negotiationRepository.save(offer);

        sendNotification(
                offer.getOfferedBy(),
                "Price Offer " + normalizedDecision,
                user.getName() + " has "
                        + normalizedDecision.toLowerCase(Locale.ROOT)
                        + " your price offer of Rs. "
                        + offer.getOfferedPrice(),
                "PRICE_" + normalizedDecision,
                offer.getId()
        );

        return updatedOffer;
    }

    // Negotiation history
    public List<PriceNegotiation> getNegotiationHistory(
            Long requestId, String authenticatedEmail) {

        User user = getAuthenticatedUser(authenticatedEmail);

        LearningRequest request = getAcceptedRequest(requestId);

        if (!isParticipant(request, user)) {
            throw new AccessDeniedException(
                    "You cannot view this negotiation history");
        }

        return negotiationRepository
                .findByLearningRequestIdOrderByCreatedAtAsc(requestId);
    }

    // Save offer
    private PriceNegotiation saveOffer(
            LearningRequest request,
            User user,
            PriceNegotiationDTO dto) {

        validatePrice(dto.getOfferedPrice());

        PriceNegotiation offer = new PriceNegotiation();
        offer.setLearningRequest(request);
        offer.setOfferedBy(user);
        offer.setOfferedPrice(dto.getOfferedPrice());
        offer.setMessage(dto.getMessage());
        offer.setStatus("PENDING");

        return negotiationRepository.save(offer);
    }

    // Create notification
    private void sendNotification(
            User receiver,
            String title,
            String message,
            String type,
            Long referenceId) {

        Notification notification = new Notification();
        notification.setUser(receiver);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setType(type);
        notification.setReferenceId(referenceId);

        notificationRepository.save(notification);
    }

    private User getOtherParticipant(
            LearningRequest request, User user) {

        if (user.getId().equals(request.getLearner().getId())) {
            return request.getTeacher();
        }

        return request.getLearner();
    }

    private void validatePrice(BigDecimal price) {

        if (price == null
                || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Price must be greater than zero");
        }
    }

    private LearningRequest getAcceptedRequest(Long requestId) {

        LearningRequest request = requestRepository.findById(requestId)
                .orElseThrow(() ->
                        new RuntimeException("Learning request not found"));

        if (!"ACCEPTED".equals(request.getStatus())) {
            throw new IllegalArgumentException(
                    "Learning request must be accepted first");
        }

        return request;
    }

    private boolean isParticipant(
            LearningRequest request, User user) {

        return user.getId().equals(request.getLearner().getId())
                || user.getId().equals(request.getTeacher().getId());
    }
}
