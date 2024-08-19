package com.chendev.nearbite.repository;

import com.chendev.nearbite.entity.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "restaurant.owner", "user"})
    Optional<Order> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant"})
    List<Order> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "user"})
    List<Order> findByRestaurantId(Long restaurantId);

    @EntityGraph(attributePaths = {"items", "items.menuItem", "restaurant", "user"})
    Optional<Order> findByIdempotencyKey(String idempotencyKey);
}