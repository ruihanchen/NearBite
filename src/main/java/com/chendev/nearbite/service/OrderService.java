package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.OrderDto;
import com.chendev.nearbite.dto.PlaceOrderRequest;
import com.chendev.nearbite.model.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderDto placeOrder(Long userId, PlaceOrderRequest request);

    OrderDto getOrderById(Long orderId, Long userId);

    List<OrderDto> getUserOrders(Long userId);

    OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus);

    OrderDto cancelOrder(Long orderId, Long userId);
}