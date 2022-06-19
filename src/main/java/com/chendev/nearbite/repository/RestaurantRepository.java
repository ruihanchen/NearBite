package com.chendev.nearbite.repository;

import com.chendev.nearbite.model.Restaurant;
import com.chendev.nearbite.model.enums.CuisineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByCuisineType(CuisineType cuisineType);

    boolean existsByOwnerId(Long ownerId);

    @Query(value = "SELECT r.id, r.name, r.description, r.address, r.phone_number, " +
            "r.latitude, r.longitude, r.cuisine_type, " +
            "(3959 * acos(cos(radians(:lat)) * cos(radians(r.latitude)) " +
            "* cos(radians(r.longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(r.latitude)))) " +
            "AS distance FROM restaurants r " +
            "WHERE (3959 * acos(cos(radians(:lat)) * cos(radians(r.latitude)) " +
            "* cos(radians(r.longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(r.latitude)))) < :radius " +
            "ORDER BY distance", nativeQuery = true)
    List<Object[]> findNearby(@Param("lat") double lat, @Param("lng") double lng, @Param("radius") double radius);
}