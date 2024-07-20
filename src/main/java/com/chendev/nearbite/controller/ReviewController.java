package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.CreateReviewRequest;
import com.chendev.nearbite.dto.ReviewDto;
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
    public ResponseEntity<ReviewDto> addReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @Valid @RequestBody CreateReviewRequest request) {
        ReviewDto review = reviewService.addReview(currentUser.getId(), request.getRestaurantId(),
                request.getRating(), request.getComment());
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewDto> updateReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody CreateReviewRequest request) {
        return ResponseEntity.ok(reviewService.updateReview(id, currentUser.getId(),
                request.getRating(), request.getComment()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                             @PathVariable Long id) {
        reviewService.deleteReview(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}