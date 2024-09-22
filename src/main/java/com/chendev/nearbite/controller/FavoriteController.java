package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.response.FavoriteResponse;
import com.chendev.nearbite.dto.response.RestaurantResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final UserService userService;

    public FavoriteController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<Set<Long>> getFavorites(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(userService.getFavoriteIds(currentUser.getId()));
    }

    @GetMapping("/restaurants")
    public ResponseEntity<List<RestaurantResponse>> getFavoriteRestaurants(
            @AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(userService.getFavoriteRestaurants(currentUser.getId()));
    }

    @GetMapping("/{restaurantId}")
    public ResponseEntity<FavoriteResponse> checkFavorite(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long restaurantId) {
        boolean favorited = userService.isFavorite(currentUser.getId(), restaurantId);
        return ResponseEntity.ok(new FavoriteResponse(favorited));
    }

    @PostMapping("/{restaurantId}")
    public ResponseEntity<FavoriteResponse> toggleFavorite(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long restaurantId) {
        boolean favorited = userService.toggleFavorite(currentUser.getId(), restaurantId);
        return ResponseEntity.ok(new FavoriteResponse(favorited));
    }
}