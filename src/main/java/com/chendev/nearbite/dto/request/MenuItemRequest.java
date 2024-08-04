package com.chendev.nearbite.dto.request;

import lombok.Data;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Data
public class MenuItemRequest {

    @NotBlank(message = "Item name is required")
    @Size(max = 100, message = "Name must be 100 characters or less")
    private String name;

    @Size(max = 500, message = "Description must be 500 characters or less")
    private String description;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    @DecimalMax(value = "9999.99", message = "Price cannot exceed $9999.99")
    private BigDecimal price;

    @Size(max = 255, message = "Image URL must be 255 characters or less")
    private String imgUrl;

    private boolean available = true;

    @NotNull(message = "Restaurant ID is required")
    private Long restaurantId;
}