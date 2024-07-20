package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.MenuItemDto;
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
    public ResponseEntity<List<MenuItemDto>> getMenu(@PathVariable Long restaurantId) {
        return ResponseEntity.ok(menuService.getMenuByRestaurant(restaurantId));
    }

    @PostMapping
    public ResponseEntity<MenuItemDto> addMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                                   @Valid @RequestBody MenuItemDto dto) {
        MenuItemDto created = menuService.addMenuItem(dto, currentUser.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<MenuItemDto> updateMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                                      @PathVariable Long id,
                                                      @Valid @RequestBody MenuItemDto dto) {
        return ResponseEntity.ok(menuService.updateMenuItem(id, dto, currentUser.getId()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMenuItem(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @PathVariable Long id) {
        menuService.deleteMenuItem(id, currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}