package com.chendev.nearbite.dto;

import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.enums.CuisineType;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class RestaurantDto {

    private Long id;

    @NotBlank(message = "Restaurant name is required")
    private String name;
    private String description;
    private String address;
    private String phoneNumber;
    private double latitude;
    private double longitude;
    private CuisineType cuisineType;
    private Long ownerId;

    public static RestaurantDto fromEntity(Restaurant restaurant) {
        RestaurantDto dto = new RestaurantDto();
        dto.setId(restaurant.getId());
        dto.setName(restaurant.getName());
        dto.setDescription(restaurant.getDescription());
        dto.setAddress(restaurant.getAddress());
        dto.setPhoneNumber(restaurant.getPhoneNumber());
        dto.setLatitude(restaurant.getLatitude());
        dto.setLongitude(restaurant.getLongitude());
        dto.setCuisineType(restaurant.getCuisineType());
        if (restaurant.getOwner() != null) {
            dto.setOwnerId(restaurant.getOwner().getId());
        }
        return dto;
    }
}