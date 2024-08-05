package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.request.AddToCartRequest;
import com.chendev.nearbite.dto.response.CartItemResponse;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.repository.MenuItemRepository;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class CartService {

    private static final long CART_TTL_HOURS = 24;

    private final RedisTemplate<String, String> redisTemplate;
    private final MenuItemRepository menuItemRepository;

    public CartService(RedisTemplate<String, String> redisTemplate, MenuItemRepository menuItemRepository) {
        this.redisTemplate = redisTemplate;
        this.menuItemRepository = menuItemRepository;
    }

    public void addToCart(Long userId, AddToCartRequest request) {
        MenuItem item = menuItemRepository.findById(request.getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));

        String cartKey = cartKey(userId);

        // all items in cart must be from same restaurant
        Map<Object, Object> existing = redisTemplate.opsForHash().entries(cartKey);
        if (!existing.isEmpty()) {
            Long firstItemId = Long.parseLong(existing.keySet().iterator().next().toString());
            menuItemRepository.findById(firstItemId).ifPresent(existingItem -> {
                if (!existingItem.getRestaurant().getId().equals(item.getRestaurant().getId())) {
                    throw new BadRequestException("Can only order from one restaurant at a time. Clear your cart first.");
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
        redisTemplate.expire(cartKey, CART_TTL_HOURS, TimeUnit.HOURS);
    }

    public void updateQuantity(Long userId, Long menuItemId, int quantity) {
        String cartKey = cartKey(userId);
        if (quantity <= 0) {
            redisTemplate.opsForHash().delete(cartKey, menuItemId.toString());
        } else {
            redisTemplate.opsForHash().put(cartKey, menuItemId.toString(), String.valueOf(quantity));
        }
        redisTemplate.expire(cartKey, CART_TTL_HOURS, TimeUnit.HOURS);
    }

    public void removeFromCart(Long userId, Long menuItemId) {
        String cartKey = cartKey(userId);
        redisTemplate.opsForHash().delete(cartKey, menuItemId.toString());
        redisTemplate.expire(cartKey, CART_TTL_HOURS, TimeUnit.HOURS);
    }

    public List<CartItemResponse> getCart(Long userId) {
        Map<Object, Object> entries = redisTemplate.opsForHash().entries(cartKey(userId));
        if (entries.isEmpty()) {
            return List.of();
        }

        // batch load instead of one-by-one
        List<Long> menuItemIds = entries.keySet().stream()
                .map(key -> Long.parseLong(key.toString()))
                .toList();
        Map<Long, MenuItem> itemMap = menuItemRepository.findAllById(menuItemIds).stream()
                .collect(Collectors.toMap(MenuItem::getId, item -> item));

        List<CartItemResponse> cartItems = new ArrayList<>();
        for (Map.Entry<Object, Object> entry : entries.entrySet()) {
            Long menuItemId = Long.parseLong(entry.getKey().toString());
            MenuItem item = itemMap.get(menuItemId);
            if (item == null) {
                continue; // owner may have deleted this item after it was carted
            }

            int quantity = Integer.parseInt(entry.getValue().toString());
            cartItems.add(new CartItemResponse(
                    item.getId(), item.getName(), item.getPrice(), quantity, item.getImgUrl()));
        }

        return cartItems;
    }

    public void clearCart(Long userId) {
        redisTemplate.delete(cartKey(userId));
    }

    private String cartKey(Long userId) {
        return "cart:" + userId;
    }
}