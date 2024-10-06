package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.ReviewRequest;
import com.chendev.nearbite.dto.response.ReviewResponse;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.exception.ForbiddenException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.Review;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.ReviewRepository;
import com.chendev.nearbite.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private static final int MAX_REVIEWS_PER_RESTAURANT = 50;

    private final ReviewRepository reviewRepository;
    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public ReviewService(ReviewRepository reviewRepository, RestaurantRepository restaurantRepository,
                         UserRepository userRepository, OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @Transactional
    public ReviewResponse addReview(ReviewRequest request, Long userId) {
        // only customers who received their food can leave a review
        if (!orderRepository.existsByUserIdAndRestaurantIdAndStatus(
                userId, request.getRestaurantId(), OrderStatus.DELIVERED)) {
            throw new BadRequestException("You can only review restaurants you've ordered from");
        }

        if (reviewRepository.existsByUserIdAndRestaurantId(userId, request.getRestaurantId())) {
            throw new ConflictException("You have already reviewed this restaurant");
        }

        // delivered order exists, so both user and restaurant are guaranteed to be in DB.
        // getReferenceById returns a proxy without hitting DB.
        User user = userRepository.getReferenceById(userId);
        Restaurant restaurant = restaurantRepository.getReferenceById(request.getRestaurantId());

        Review review = new Review();
        review.setUser(user);
        review.setRestaurant(restaurant);
        review.setRating(request.getRating());
        review.setComment(request.getComment());

        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional(readOnly = true)
    public List<ReviewResponse> getReviewsByRestaurant(Long restaurantId) {
        return reviewRepository
                .findByRestaurantIdOrderByCreatedAtDesc(
                        restaurantId,
                        PageRequest.of(0, MAX_REVIEWS_PER_RESTAURANT))
                .map(ReviewResponse::from)
                .getContent();
    }

    @Transactional
    public ReviewResponse updateReview(Long reviewId, ReviewRequest request, Long userId) {
        Review review = findAndCheckAuthorship(reviewId, userId);
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        return ReviewResponse.from(reviewRepository.save(review));
    }

    @Transactional
    public void deleteReview(Long reviewId, Long userId) {
        Review review = findAndCheckAuthorship(reviewId, userId);
        reviewRepository.delete(review);
    }

    private Review findAndCheckAuthorship(Long reviewId, Long userId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        if (!review.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Not your review");
        }

        return review;
    }
}