package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.RestaurantRequest;
import com.chendev.nearbite.dto.response.RestaurantResponse;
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
    public ResponseEntity<List<RestaurantResponse>> getRestaurants(
            @RequestParam(required = false) CuisineType cuisine) {
        return ResponseEntity.ok(restaurantService.getRestaurants(cuisine));
    }

    @GetMapping("/nearby")
    public ResponseEntity<List<RestaurantResponse>> getNearbyRestaurants(
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5") double radius) {
        return ResponseEntity.ok(restaurantService.findNearby(lat, lng, radius));
    }

    @GetMapping("/mine")
    public ResponseEntity<RestaurantResponse> getMyRestaurant(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(restaurantService.getMyRestaurant(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RestaurantResponse> getRestaurantById(@PathVariable Long id) {
        return ResponseEntity.ok(restaurantService.getRestaurantById(id));
    }

    @PostMapping
    public ResponseEntity<RestaurantResponse> createRestaurant(@AuthenticationPrincipal UserPrincipal currentUser,
                                                               @Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(restaurantService.createRestaurant(request, currentUser.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<RestaurantResponse> updateRestaurant(@AuthenticationPrincipal UserPrincipal currentUser,
                                                               @PathVariable Long id,
                                                               @Valid @RequestBody RestaurantRequest request) {
        return ResponseEntity.ok(restaurantService.updateRestaurant(id, request, currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRestaurant(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable Long id) {
        restaurantService.deleteRestaurant(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}