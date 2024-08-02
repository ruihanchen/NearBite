package com.chendev.nearbite.dto.response;

import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.enums.CuisineType;
import com.chendev.nearbite.repository.RestaurantRepository.NearbyProjection;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RestaurantResponse(
        Long id,
        String name,
        String description,
        String address,
        String phoneNumber,
        double latitude,
        double longitude,
        CuisineType cuisineType,
        Double distance,
        Double averageRating
) {

    public static RestaurantResponse from(Restaurant entity) {
        return new RestaurantResponse(
                entity.getId(), entity.getName(), entity.getDescription(),
                entity.getAddress(), entity.getPhoneNumber(),
                entity.getLatitude(), entity.getLongitude(),
                entity.getCuisineType(),
                null, null
        );
    }

    public static RestaurantResponse fromNearby(NearbyProjection p) {
        return new RestaurantResponse(
                p.getId(), p.getName(), p.getDescription(),
                p.getAddress(), p.getPhoneNumber(),
                p.getLatitude(), p.getLongitude(),
                p.getCuisineType() != null ? CuisineType.valueOf(p.getCuisineType()) : null,
                p.getDistance(), p.getAverageRating()
        );
    }
}