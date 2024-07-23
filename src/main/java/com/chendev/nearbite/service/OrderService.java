package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.OrderDto;
import com.chendev.nearbite.dto.PlaceOrderRequest;
import com.chendev.nearbite.entity.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderDto placeOrder(Long userId, PlaceOrderRequest request);

    OrderDto getOrderById(Long orderId, Long userId);

    List<OrderDto> getUserOrders(Long userId);

    List<OrderDto> getRestaurantOrders(Long restaurantId, Long ownerId);

    OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus, Long ownerId);

    OrderDto cancelOrder(Long orderId, Long userId);
}