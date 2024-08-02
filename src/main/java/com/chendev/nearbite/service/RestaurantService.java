package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.RestaurantRequest;
import com.chendev.nearbite.dto.response.RestaurantResponse;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.exception.ForbiddenException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.CuisineType;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;

    public RestaurantService(RestaurantRepository restaurantRepository, UserRepository userRepository) {
        this.restaurantRepository = restaurantRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> getRestaurants(CuisineType cuisineType) {
        List<Restaurant> restaurants = (cuisineType != null)
                ? restaurantRepository.findByCuisineType(cuisineType)
                : restaurantRepository.findAll();

        return restaurants.stream()
                .map(RestaurantResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
        return RestaurantResponse.from(restaurant);
    }

    @Transactional(readOnly = true)
    public RestaurantResponse getMyRestaurant(Long ownerId) {
        Restaurant restaurant = restaurantRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("You don't have a restaurant yet"));
        return RestaurantResponse.from(restaurant);
    }

    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request, Long ownerId) {
        if (restaurantRepository.existsByOwnerId(ownerId)) {
            throw new ConflictException("Owner already has a restaurant");
        }

        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Restaurant restaurant = new Restaurant();
        applyFields(restaurant, request);
        restaurant.setOwner(owner);

        try {
            return RestaurantResponse.from(restaurantRepository.save(restaurant));
        } catch (DataIntegrityViolationException ex) {
            // UNIQUE(owner_id) caught the race between existsByOwnerId and save
            throw new ConflictException("Owner already has a restaurant");
        }
    }

    @Transactional
    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request, Long ownerId) {
        Restaurant restaurant = findAndCheckOwnership(id, ownerId);
        applyFields(restaurant, request);
        return RestaurantResponse.from(restaurantRepository.save(restaurant));
    }

    @Transactional
    public void deleteRestaurant(Long id, Long ownerId) {
        Restaurant restaurant = findAndCheckOwnership(id, ownerId);

        try {
            restaurantRepository.delete(restaurant);
            // force immediate execution so FK violation surfaces within this try-catch
            restaurantRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            // FK from orders, menu_items, reviews, user_favorites all reference restaurants
            throw new ConflictException("Cannot delete restaurant with existing data (orders, menu items, reviews, or favorites)");
        }
    }

    @Transactional(readOnly = true)
    public List<RestaurantResponse> findNearby(double lat, double lng, double radiusMiles) {
        return restaurantRepository.findNearby(lat, lng, radiusMiles).stream()
                .map(RestaurantResponse::fromNearby)
                .toList();
    }

    private Restaurant findAndCheckOwnership(Long restaurantId, Long ownerId) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + restaurantId));

        if (restaurant.getOwner() == null || !restaurant.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Not your restaurant");
        }

        return restaurant;
    }

    private void applyFields(Restaurant restaurant, RestaurantRequest request) {
        restaurant.setName(request.getName());
        restaurant.setDescription(request.getDescription());
        restaurant.setAddress(request.getAddress());
        restaurant.setPhoneNumber(request.getPhoneNumber());
        restaurant.setLatitude(request.getLatitude());
        restaurant.setLongitude(request.getLongitude());
        restaurant.setCuisineType(request.getCuisineType());
    }
}