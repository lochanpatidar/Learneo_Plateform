
package com.learneo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.learneo.dto.ReviewDTO;
import com.learneo.dto.ReviewResponse;
import com.learneo.entity.Notification;
import com.learneo.entity.Review;
import com.learneo.entity.Session;
import com.learneo.entity.User;
import com.learneo.repository.ReviewRepository;
import com.learneo.repository.SessionRepository;
import com.learneo.repository.UserRepository;
import com.learneo.repository.NotificationRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final SessionRepository sessionRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            SessionRepository sessionRepository,
            UserRepository userRepository,
            NotificationRepository notificationRepository) {

        this.reviewRepository = reviewRepository;
        this.sessionRepository = sessionRepository;
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
    }

    private User getAuthenticatedUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Create review + notify reviewee
    @Transactional
    public ReviewResponse createReview(
            ReviewDTO dto, String authenticatedEmail) {

        User reviewer = getAuthenticatedUser(authenticatedEmail);

        Session session = sessionRepository.findById(dto.getSessionId())
                .orElseThrow(() ->
                        new RuntimeException("Session not found"));

        if (!"COMPLETED".equals(session.getStatus())) {
            throw new IllegalArgumentException(
                    "Review can only be given after session completion");
        }

        boolean reviewerIsLearner =
                session.getLearner().getId().equals(reviewer.getId());

        boolean reviewerIsTeacher =
                session.getTeacher().getId().equals(reviewer.getId());

        if (!reviewerIsLearner && !reviewerIsTeacher) {
            throw new AccessDeniedException(
                    "You are not part of this session");
        }

        User expectedReviewee = reviewerIsLearner
                ? session.getTeacher()
                : session.getLearner();

        if (dto.getRevieweeId() == null
                || !expectedReviewee.getId().equals(dto.getRevieweeId())) {
            throw new AccessDeniedException(
                    "You can only review the other session participant");
        }

        if (dto.getRating() == null
                || dto.getRating() < 1
                || dto.getRating() > 5) {
            throw new IllegalArgumentException(
                    "Rating must be between 1 and 5");
        }

        if (reviewRepository.existsBySessionIdAndReviewerId(
                session.getId(), reviewer.getId())) {
            throw new IllegalArgumentException(
                    "You have already reviewed this session");
        }

        Review review = new Review();
        review.setSession(session);
        review.setReviewer(reviewer);
        review.setReviewee(expectedReviewee);
        review.setRating(dto.getRating());
        review.setComment(dto.getComment());

        Review savedReview = reviewRepository.save(review);

        Notification notification = new Notification();
        notification.setUser(expectedReviewee);
        notification.setTitle("New Review Received");
        notification.setMessage(
                reviewer.getName() + " gave you a "
                + dto.getRating() + "-star review.");
        notification.setType("NEW_REVIEW");
        notification.setReferenceId(savedReview.getId());

        notificationRepository.save(notification);

        return convertToResponse(savedReview);
    }

    // Get reviews received by a user
    public List<ReviewResponse> getReviewsForUser(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return reviewRepository
                .findByRevieweeIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Get reviews given by a user
    public List<ReviewResponse> getReviewsByReviewer(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        return reviewRepository
                .findByReviewerIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // Calculate average rating
    public Double getAverageRating(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }

        List<Review> reviews = reviewRepository.findByRevieweeId(userId);

        if (reviews.isEmpty()) {
            return 0.0;
        }

        double average = reviews.stream()
                .mapToInt(Review::getRating)
                .average()
                .orElse(0.0);

        return Math.round(average * 100.0) / 100.0;
    }

    // Convert entity to response DTO
    private ReviewResponse convertToResponse(Review review) {

        ReviewResponse response = new ReviewResponse();

        response.setId(review.getId());
        response.setSessionId(review.getSession().getId());
        response.setReviewerId(review.getReviewer().getId());
        response.setReviewerName(review.getReviewer().getName());
        response.setRevieweeId(review.getReviewee().getId());
        response.setRevieweeName(review.getReviewee().getName());
        response.setRating(review.getRating());
        response.setComment(review.getComment());
        response.setCreatedAt(review.getCreatedAt());

        return response;
    }
}
