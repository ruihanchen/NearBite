package com.chendev.nearbite.service.impl;

import com.chendev.nearbite.dto.AddToCartRequest;
import com.chendev.nearbite.dto.CartItemDto;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.service.CartService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class CartServiceImpl implements CartService {

    private final RedisTemplate<String, String> redisTemplate;
    private final MenuItemRepository menuItemRepository;

    public CartServiceImpl(RedisTemplate<String, String> redisTemplate, MenuItemRepository menuItemRepository) {
        this.redisTemplate = redisTemplate;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public void addToCart(Long userId, AddToCartRequest request) {
        MenuItem item = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));

        String cartKey = "cart:" + userId;

        // make sure all items in cart are from the same restaurant
        Map<Object, Object> existing = redisTemplate.opsForHash().entries(cartKey);
        if (!existing.isEmpty()) {
            Long firstItemId = Long.parseLong(existing.keySet().iterator().next().toString());
            menuItemRepository.findById(firstItemId).ifPresent(existingItem -> {
                if (!existingItem.getRestaurant().getId().equals(item.getRestaurant().getId())) {
                    throw new RuntimeException("Can only order from one restaurant at a time. Clear your cart first.");
                }
            });
        }

        String itemIdStr = request.getMenuItemId().toString();

        // if item already in cart, add to existing quantity
        String existingQty = (String) redisTemplate.opsForHash().get(cartKey, itemIdStr);
        int newQuantity = request.getQuantity();
        if (existingQty != null) {
            newQuantity += Integer.parseInt(existingQty);
        }

        redisTemplate.opsForHash().put(cartKey, itemIdStr, String.valueOf(newQuantity));
    }

    @Override
    public void updateQuantity(Long userId, Long menuItemId, int quantity) {
        String cartKey = "cart:" + userId;
        if (quantity <= 0) {
            redisTemplate.opsForHash().delete(cartKey, menuItemId.toString());
        } else {
            redisTemplate.opsForHash().put(cartKey, menuItemId.toString(), String.valueOf(quantity));
        }
    }

    @Override
    public void removeFromCart(Long userId, Long menuItemId) {
        redisTemplate.opsForHash().delete("cart:" + userId, menuItemId.toString());
    }

    @Override
    public List<CartItemDto> getCart(Long userId) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries("cart:" + userId);
        List<CartItemDto> cartItems = new ArrayList<>();

        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            Long menuItemId = Long.parseLong(entry.getKey().toString());
            int quantity = Integer.parseInt(entry.getValue().toString());

            menuItemRepository.findById(menuItemId).ifPresent(item -> {
                CartItemDto dto = new CartItemDto();
                dto.setMenuItemId(item.getId());
                dto.setName(item.getName());
                dto.setPrice(item.getPrice());
                dto.setQuantity(quantity);
                dto.setImgUrl(item.getImgUrl());
                cartItems.add(dto);
            });
        }

        return cartItems;
    }

    @Override
    public void clearCart(Long userId) {
        redisTemplate.delete("cart:" + userId);
    }
}