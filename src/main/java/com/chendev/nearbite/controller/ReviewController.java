package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.ReviewDto;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.ReviewService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewDto> addReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @RequestBody Map<String, Object> body) {
        Long restaurantId = Long.valueOf(body.get("restaurantId").toString());
        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = (String) body.get("comment");

        ReviewDto review = reviewService.addReview(currentUser.getId(), restaurantId, rating, comment);
        return ResponseEntity.status(HttpStatus.CREATED).body(review);
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<ReviewDto>> getReviewsByRestaurant(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(reviewService.getReviewsByRestaurant(restaurantId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewDto> updateReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                                  @PathVariable Long id,
                                                  @RequestBody Map<String, Object> body) {
        int rating = Integer.parseInt(body.get("rating").toString());
        String comment = (String) body.get("comment");

        return ResponseEntity.ok(reviewService.updateReview(id, currentUser.getId(), rating, comment));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReview(@AuthenticationPrincipal UserPrincipal currentUser,
                                             @PathVariable Long id) {
        reviewService.deleteReview(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}