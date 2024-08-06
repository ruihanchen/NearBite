package com.chendev.nearbite.dto.response;

import com.chendev.nearbite.entity.Review;

import java.time.LocalDateTime;

public record ReviewResponse(
        Long id,
        Long userId,
        String userFirstName,
        Long restaurantId,
        int rating,
        String comment,
        LocalDateTime createdAt
) {

    public static ReviewResponse from(Review review) {
        return new ReviewResponse(
                review.getId(),
                review.getUser().getId(),
                review.getUser().getFirstName(),
                review.getRestaurant().getId(),
                review.getRating(),
                review.getComment(),
                review.getCreatedAt()
        );
    }
}