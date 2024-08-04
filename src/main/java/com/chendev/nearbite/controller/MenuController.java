package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.MenuItemRequest;
import com.chendev.nearbite.dto.response.MenuItemResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.MenuService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final MenuService menuService;

    public MenuController(MenuService menuService) {
        this.menuService = menuService;
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<MenuItemResponse>> getMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuService.getMenuByRestaurant(restaurantId));
    }

    @PostMapping
    public ResponseEntity<MenuItemResponse> addMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                                        @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(menuService.addMenuItem(request, currentUser.getId()));
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItemResponse> updateMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                                           @PathVariable Long id,
                                                           @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuService.updateMenuItem(id, request, currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @PathVariable Long id) {
        menuService.deleteMenuItem(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}