package com.chendev.nearbite.repository;

import com.chendev.nearbite.entity.MenuItem;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    List<MenuItem> findByRestaurantId(Long restaurantId);

    // findAllById doesn't join fetch, causes N+1 when accessing item.getRestaurant()
    @EntityGraph(attributePaths = {"restaurant"})
    List<MenuItem> findAllByIdIn(List<Long> ids);

    // ownership check needs restaurant.owner, two lazy loads without this
    @EntityGraph(attributePaths = {"restaurant", "restaurant.owner"})
    Optional<MenuItem> findWithOwnerById(Long id);
}