package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.ReviewDto;
import java.util.List;

public interface ReviewService {

    ReviewDto addReview(Long userId, Long restaurantId, int rating, String comment);

    List<ReviewDto> getReviewsByRestaurant(Long restaurantId);

    ReviewDto updateReview(Long reviewId, Long userId, int rating, String comment);

    void deleteReview(Long reviewId, Long userId);
}