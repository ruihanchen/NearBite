package com.chendev.nearbite.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDto {

    private Long menuItemId;
    private String name;
    private BigDecimal price;
    private int quantity;
    private String imgUrl;
}