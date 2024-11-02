package com.chendev.nearbite.dto.response;

import java.math.BigDecimal;

public record CartItemResponse(
        Long menuItemId,
        String name,
        BigDecimal price,
        int quantity,
        String imgUrl,
        Long restaurantId,
        String restaurantName
) {
}