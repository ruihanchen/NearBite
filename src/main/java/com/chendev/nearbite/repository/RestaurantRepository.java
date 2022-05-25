package com.chendev.nearbite.repository;

import com.chendev.nearbite.model.Restaurant;
import com.chendev.nearbite.model.enums.CuisineType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByCuisineType(CuisineType cuisineType);

    boolean existsByOwnerId(Long ownerId);
}