package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.AddToCartRequest;
import com.chendev.nearbite.dto.CartItemDto;

import java.util.List;

public interface CartService {

    void addToCart(Long userId, AddToCartRequest request);

    void removeFromCart(Long userId, Long menuItemId);

    List<CartItemDto> getCart(Long userId);

    void clearCart(Long userId);
}