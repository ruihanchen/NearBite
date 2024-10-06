package com.chendev.nearbite.repository;

import com.chendev.nearbite.entity.Order;
import com.chendev.nearbite.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "restaurant.owner", "user"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "user"})
    Page<Order> findByUserIdOrderByOrderTimeDesc(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "user"})
    Page<Order> findByRestaurantIdOrderByOrderTimeDesc(Long restaurantId, Pageable pageable);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "user"})
    Optional<Order> findByIdempotencyKey(String idempotencyKey);

    boolean existsByUserIdAndRestaurantIdAndStatus(Long userId, Long restaurantId, OrderStatus status);
}