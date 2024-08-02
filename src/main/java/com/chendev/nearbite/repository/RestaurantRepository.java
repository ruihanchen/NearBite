package com.chendev.nearbite.repository;

import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.enums.CuisineType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    List<Restaurant> findByCuisineType(CuisineType cuisineType);

    boolean existsByOwnerId(Long ownerId);

    Optional<Restaurant> findByOwnerId(Long ownerId);

    // native for haversine; 3959 = earth radius in miles, use 6371 for km
    @Query(value = "SELECT r.id, r.name, r.description, r.address, " +
            "r.phone_number AS phoneNumber, r.latitude, r.longitude, " +
            "r.cuisine_type AS cuisineType, " +
            "(3959 * acos(cos(radians(:lat)) * cos(radians(r.latitude)) " +
            "* cos(radians(r.longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(r.latitude)))) " +
            "AS distance, " +
            "(SELECT AVG(rev.rating) FROM reviews rev WHERE rev.restaurant_id = r.id) AS averageRating " +
            "FROM restaurants r " +
            "WHERE (3959 * acos(cos(radians(:lat)) * cos(radians(r.latitude)) " +
            "* cos(radians(r.longitude) - radians(:lng)) + sin(radians(:lat)) * sin(radians(r.latitude)))) < :radius " +
            "ORDER BY distance", nativeQuery = true)
    List<NearbyProjection> findNearby(@Param("lat") double lat, @Param("lng") double lng, @Param("radius") double radius);

    interface NearbyProjection {
        Long getId();
        String getName();
        String getDescription();
        String getAddress();
        String getPhoneNumber();
        Double getLatitude();
        Double getLongitude();
        String getCuisineType();
        Double getDistance();
        Double getAverageRating();
    }
}