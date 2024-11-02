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
    private static final int MAX_ITEM_QUANTITY = 99;
    private static final String QTY_LIMIT_MSG =
            "Cart quantity cannot exceed " + MAX_ITEM_QUANTITY + " per item";

    private final RedisTemplate<String, String> redisTemplate;
    private final MenuItemRepository menuItemRepository;

    public CartService(RedisTemplate<String, String> redisTemplate, MenuItemRepository menuItemRepository) {
        this.redisTemplate = redisTemplate;
        this.menuItemRepository = menuItemRepository;
    }

    public void addToCart(Long userId, AddToCartRequest request) {
        if (!menuItemRepository.existsById(request.getMenuItemId())) {
            throw new ResourceNotFoundException("Menu item not found");
        }
        // cross-restaurant validation is OrderService's job (restaurantCount check inside TX).
        // frontend shows a confirm dialog for the common case.

        String cartKey = cartKey(userId);
        String itemKey = request.getMenuItemId().toString();

        // HINCRBY is atomic, no lost updates under concurrent adds
        Long newQty = redisTemplate.opsForHash().increment(cartKey, itemKey, request.getQuantity());
        if (newQty != null && newQty > MAX_ITEM_QUANTITY) {
            redisTemplate.opsForHash().increment(cartKey, itemKey, -request.getQuantity());
            throw new BadRequestException(QTY_LIMIT_MSG);
        }
        redisTemplate.expire(cartKey, CART_TTL_HOURS, TimeUnit.HOURS);
    }

    public void updateQuantity(Long userId, Long menuItemId, int quantity) {
        String cartKey = cartKey(userId);
        if (quantity <= 0) {
            redisTemplate.opsForHash().delete(cartKey, menuItemId.toString());
        } else {
            enforceQuantityBound(quantity);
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

        // same as placeOrder: cartItem only has the ID, fetching individually would hit N+1 per getRestaurant()
        List<Long> menuItemIds = entries.keySet().stream()
                .map(key -> Long.parseLong(key.toString()))
                .toList();
        Map<Long, MenuItem> itemMap = menuItemRepository.findAllByIdIn(menuItemIds).stream()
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
                    item.getId(), item.getName(), item.getPrice(), quantity, item.getImgUrl(),
                    item.getRestaurant().getId(), item.getRestaurant().getName()));
        }

        return cartItems;
    }

    public void clearCart(Long userId) {
        redisTemplate.delete(cartKey(userId));
    }

    private void enforceQuantityBound(int quantity) {
        if (quantity > MAX_ITEM_QUANTITY) {
            throw new BadRequestException(QTY_LIMIT_MSG);
        }
    }

    private String cartKey(Long userId) {
        return "cart:" + userId;
    }
}