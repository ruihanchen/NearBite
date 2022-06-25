package com.chendev.nearbite.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ReviewDto {

    private Long id;
    private Long userId;
    private String userFirstName;
    private Long restaurantId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}