package com.chendev.nearbite.service.impl;

import com.chendev.nearbite.dto.NearbyRestaurantDto;
import com.chendev.nearbite.dto.RestaurantDto;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.CuisineType;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.service.RestaurantService;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantServiceImpl(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<RestaurantDto> getAllRestaurants() {
        return restaurantRepository.findAll()
                .stream()
                .map(RestaurantDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public List<RestaurantDto> getRestaurantsByCuisine(CuisineType cuisineType) {
        return restaurantRepository.findByCuisineType(cuisineType)
                .stream()
                .map(RestaurantDto::fromEntity)
                .collect(Collectors.toList());
    }

    @Override
    public RestaurantDto getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return RestaurantDto.fromEntity(restaurant);
    }

    @Override
    public RestaurantDto getMyRestaurant(Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("You don't have a restaurant yet"));
        return RestaurantDto.fromEntity(restaurant);
    }

    @Override
    public RestaurantDto createRestaurant(RestaurantDto dto, Long ownerId) {
        // one restaurant per owner for now
        if (restaurantRepository.existsByOwnerId(ownerId)) {
            throw new RuntimeException("Owner already has a restaurant");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));

        Restaurant restaurant = new Restaurant();
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhoneNumber(dto.getPhoneNumber());
        restaurant.setLatitude(dto.getLatitude());
        restaurant.setLongitude(dto.getLongitude());
        restaurant.setCuisineType(dto.getCuisineType());
        restaurant.setOwner(owner);
        Restaurant saved = restaurantRepository.save(restaurant);
        return RestaurantDto.fromEntity(saved);
    }

    @Override
    public RestaurantDto updateRestaurant(Long id, RestaurantDto dto) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        restaurant.setName(dto.getName());
        restaurant.setDescription(dto.getDescription());
        restaurant.setAddress(dto.getAddress());
        restaurant.setPhoneNumber(dto.getPhoneNumber());
        restaurant.setLatitude(dto.getLatitude());
        restaurant.setLongitude(dto.getLongitude());
        restaurant.setCuisineType(dto.getCuisineType());
        Restaurant saved = restaurantRepository.save(restaurant);
        return RestaurantDto.fromEntity(saved);
    }

    @Override
    public void deleteRestaurant(Long id) {
        if (!restaurantRepository.existsById(id)) {
            throw new ResourceNotFoundException("Restaurant not found with id: " + id);
        }
        restaurantRepository.deleteById(id);
    }

    @Override
    public List<NearbyRestaurantDto> findNearby(double lat, double lng, double radiusMiles) {
        List<Object[]> results = restaurantRepository.findNearby(lat, lng, radiusMiles);
        List<NearbyRestaurantDto> nearby = new ArrayList<>();

        for (Object[] row : results) {
            NearbyRestaurantDto dto = new NearbyRestaurantDto();
            dto.setId(((Number) row[0]).longValue());
            dto.setName((String) row[1]);
            dto.setDescription((String) row[2]);
            dto.setAddress((String) row[3]);
            dto.setPhoneNumber((String) row[4]);
            dto.setLatitude((Double) row[5]);
            dto.setLongitude((Double) row[6]);
            if (row[7] != null) {
                dto.setCuisineType(CuisineType.valueOf((String) row[7]));
            }
            dto.setDistance((Double) row[8]);
            if (row[9] != null) {
                dto.setAverageRating(((Number) row[9]).doubleValue());
            }
            nearby.add(dto);
        }

        return nearby;
    }
}