package com.chendev.nearbite.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PlaceOrderRequest {

    @NotBlank(message = "Delivery address is required")
    @Size(max = 500, message = "Delivery address must be 500 characters or less")
    private String deliveryAddress;

    @Size(max = 36, message = "Idempotency key must be 36 characters or less")
    private String idempotencyKey;
}