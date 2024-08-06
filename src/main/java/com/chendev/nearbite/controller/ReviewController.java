package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.ReviewRequest;
import com.chendev.nearbite.dto.response.ReviewResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewResponse> addReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                                    @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.addReview(request, currentUser.getId()));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewResponse>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                                       @PathVariable Long id,
                                                       @Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(reviewService.updateReview(id, request, currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                             @PathVariable Long id) {
        reviewService.deleteReview(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}