package com.chendev.nearbite.dto;

import com.chendev.nearbite.entity.enums.CuisineType;
import lombok.Data;

@Data
public class NearbyRestaurantDto {

    private Long id;
    private String name;
    private String description;
    private String address;
    private String phoneNumber;
    private double latitude;
    private double longitude;
    private CuisineType cuisineType;
    private double distance;
    private Double averageRating;
}