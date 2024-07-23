package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.NearbyRestaurantDto;
import com.chendev.nearbite.dto.RestaurantDto;
import com.chendev.nearbite.entity.enums.CuisineType;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/restaurants")
public class RestaurantController {

    private final RestaurantService restaurantService;

    public RestaurantController(RestaurantService restaurantService) {
        this.restaurantService = restaurantService;
    }

    @GetMapping
    public ResponseEntity<List<RestaurantDto>> getAllRestaurants(
            @RequestParam(required = false) CuisineType cuisine) {
        if (cuisine != null) {
            return ResponseEntity.ok(restaurantService.getRestaurantsByCuisine(cuisine));
        }
        return ResponseEntity.ok(restaurantService.getAllRestaurants());
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<NearbyRestaurantDto>> getNearbyRestaurants(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5") double radius) {
        return ResponseEntity.ok(restaurantService.findNearby(lat, lng, radius));
    }

    @GetMapping("/mine")
    public ResponseEntity<RestaurantDto> getMyRestaurant(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(restaurantService.getMyRestaurant(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantDto> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @PostMapping
    public ResponseEntity<RestaurantDto> createRestaurant(@AuthenticationPrincipal UserPrincipal currentUser,
                                                          @Valid @RequestBody RestaurantDto dto) {
        RestaurantDto created = restaurantService.createRestaurant(dto, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantDto> updateRestaurant(@PathVariable Long id, @Valid @RequestBody RestaurantDto dto) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@PathVariable Long id) {
        restaurantService.deleteRestaurant(id);
        return ResponseEntity.noContent().build();
    }
}