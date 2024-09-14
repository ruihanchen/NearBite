package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.RestaurantRequest;
import com.chendev.nearbite.dto.response.RestaurantResponse;
import com.chendev.nearbite.entity.enums.CuisineType;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.RestaurantService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import java.util.List;

@Validated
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
            @RequestParam @DecimalMin("-90.0") @DecimalMax("90.0") double lat,
            @RequestParam @DecimalMin("-180.0") @DecimalMax("180.0") double lng,
            @RequestParam(defaultValue = "5") @DecimalMin("0.1") @DecimalMax("50.0") double radius) {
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