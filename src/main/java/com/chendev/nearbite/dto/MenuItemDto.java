package com.chendev.nearbite.dto;

import com.chendev.nearbite.entity.MenuItem;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class MenuItemDto {

    private Long id;

    @NotBlank(message = "Item name is required")
    private String name;

    private String description;

    @NotNull(message = "Price is required")
    private BigDecimal price;

    private String imgUrl;
    private boolean available = true;
    private Long restaurantId;

    public static MenuItemDto fromEntity(MenuItem item) {
        MenuItemDto dto = new MenuItemDto();
        dto.setId(item.getId());
        dto.setName(item.getName());
        dto.setDescription(item.getDescription());
        dto.setPrice(item.getPrice());
        dto.setImgUrl(item.getImgUrl());
        dto.setAvailable(item.isAvailable());
        dto.setRestaurantId(item.getRestaurant().getId());
        return dto;
    }
}