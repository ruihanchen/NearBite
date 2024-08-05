package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.AddToCartRequest;
import com.chendev.nearbite.dto.response.CartItemResponse;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.CartService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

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
    public ResponseEntity<String> addToCart(@AuthenticationPrincipal UserPrincipal currentUser,
                                            @Valid @RequestBody AddToCartRequest request) {
        cartService.addToCart(currentUser.getId(), request);
        return ResponseEntity.ok("Item added to cart");
    }

    @PutMapping("/update/{menuItemId}")
    public ResponseEntity<String> updateQuantity(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable Long menuItemId,
                                                 @RequestParam int quantity) {
        cartService.updateQuantity(currentUser.getId(), menuItemId, quantity);
        return ResponseEntity.ok("Cart updated");
    }

    @DeleteMapping("/remove/{menuItemId}")
    public ResponseEntity<String> removeFromCart(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable Long menuItemId) {
        cartService.removeFromCart(currentUser.getId(), menuItemId);
        return ResponseEntity.ok("Item removed from cart");
    }

    @DeleteMapping("/clear")
    public ResponseEntity<String> clearCart(@AuthenticationPrincipal UserPrincipal currentUser) {
        cartService.clearCart(currentUser.getId());
        return ResponseEntity.ok("Cart cleared");
    }
}