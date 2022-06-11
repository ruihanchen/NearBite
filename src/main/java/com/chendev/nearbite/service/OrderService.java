package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.OrderDto;
import com.chendev.nearbite.dto.PlaceOrderRequest;

import java.util.List;

public interface OrderService {

    OrderDto placeOrder(Long userId, PlaceOrderRequest request);

    OrderDto getOrderById(Long orderId);

    List<OrderDto> getUserOrders(Long userId);
}