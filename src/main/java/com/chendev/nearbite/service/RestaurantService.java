package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.NearbyRestaurantDto;
import com.chendev.nearbite.dto.RestaurantDto;
import com.chendev.nearbite.entity.enums.CuisineType;

import java.util.List;

public interface RestaurantService {

    List<RestaurantDto> getAllRestaurants();

    List<RestaurantDto> getRestaurantsByCuisine(CuisineType cuisineType);

    RestaurantDto getRestaurantById(Long id);

    RestaurantDto getMyRestaurant(Long ownerId);

    RestaurantDto createRestaurant(RestaurantDto dto, Long ownerId);

    RestaurantDto updateRestaurant(Long id, RestaurantDto dto);

    void deleteRestaurant(Long id);

    List<NearbyRestaurantDto> findNearby(double lat, double lng, double radiusMiles);
}