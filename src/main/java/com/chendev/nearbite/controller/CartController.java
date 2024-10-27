package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.AddToCartRequest;
import com.chendev.nearbite.dto.response.CartItemResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponse>> getCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(cartService.getCart(currentUser.getId()));
    }

    @PostMapping("/add")
    public ResponseEntity<Void> addToCart(@AuthenticationPrincipal UserPrincipal currentUser,
                                          @Valid @RequestBody AddToCartRequest request) {
        cartService.addToCart(currentUser.getId(), request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/update/{menuItemId}")
    public ResponseEntity<Void> updateQuantity(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @PathVariable Long menuItemId,
                                               @RequestParam @Min(0) @Max(99) int quantity) {
        cartService.updateQuantity(currentUser.getId(), menuItemId, quantity);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/remove/{menuItemId}")
    public ResponseEntity<Void> removeFromCart(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @PathVariable Long menuItemId) {
        cartService.removeFromCart(currentUser.getId(), menuItemId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.noContent().build();
    }
}