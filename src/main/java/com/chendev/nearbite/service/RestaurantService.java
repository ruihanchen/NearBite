package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.NearbyRestaurantDto;
import com.chendev.nearbite.dto.RestaurantDto;

import java.util.List;

public interface RestaurantService {

    List<RestaurantDto> getAllRestaurants();

    RestaurantDto getRestaurantById(Long id);

    RestaurantDto createRestaurant(RestaurantDto dto, Long ownerId);

    RestaurantDto updateRestaurant(Long id, RestaurantDto dto);

    void deleteRestaurant(Long id);

    List<NearbyRestaurantDto> findNearby(double lat, double lng, double radiusMiles);
}