package com.chendev.nearbite.dto.response;

import com.chendev.nearbite.entity.MenuItem;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String imgUrl,
        boolean available,
        Long restaurantId
) {

    public static MenuItemResponse from(MenuItem item) {
        return new MenuItemResponse(
                item.getId(), item.getName(), item.getDescription(),
                item.getPrice(), item.getImgUrl(), item.isAvailable(),
                item.getRestaurant().getId()
        );
    }
}