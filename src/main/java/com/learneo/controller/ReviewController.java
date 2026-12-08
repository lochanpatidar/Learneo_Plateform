
package com.learneo.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.learneo.dto.ReviewDTO;
import com.learneo.dto.ReviewResponse;
import com.learneo.service.ReviewService;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    // Create review
    @PostMapping
    public ReviewResponse createReview(
            @RequestBody ReviewDTO dto,
            @AuthenticationPrincipal UserDetails userDetails) {

        return reviewService.createReview(
                dto, userDetails.getUsername());
    }

    // Get reviews received by a user
    @GetMapping("/user/{userId}")
    public List<ReviewResponse> getReviewsForUser(
            @PathVariable Long userId) {

        return reviewService.getReviewsForUser(userId);
    }

    // Get reviews given by a user
    @GetMapping("/reviewer/{userId}")
    public List<ReviewResponse> getReviewsByReviewer(
            @PathVariable Long userId) {

        return reviewService.getReviewsByReviewer(userId);
    }

    // Get average rating of a user
    @GetMapping("/user/{userId}/average-rating")
    public Double getAverageRating(
            @PathVariable Long userId) {

        return reviewService.getAverageRating(userId);
    }
}
