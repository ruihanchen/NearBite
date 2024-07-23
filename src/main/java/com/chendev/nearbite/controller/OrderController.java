package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.OrderDto;
import com.chendev.nearbite.dto.PlaceOrderRequest;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(@AuthenticationPrincipal UserPrincipal currentUser,
                                               @RequestBody PlaceOrderRequest request) {
        OrderDto order = orderService.placeOrder(currentUser.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping
    public ResponseEntity<List<OrderDto>> getMyOrders(@AuthenticationPrincipal UserPrincipal currentUser) {
        return ResponseEntity.ok(orderService.getUserOrders(currentUser.getId()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id, currentUser.getId()));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<List<OrderDto>> getRestaurantOrders(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long restaurantId) {
        return ResponseEntity.ok(orderService.getRestaurantOrders(restaurantId, currentUser.getId()));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateStatus(@AuthenticationPrincipal UserPrincipal currentUser,
                                                 @PathVariable Long id,
                                                 @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status, currentUser.getId()));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderDto> cancelOrder(@AuthenticationPrincipal UserPrincipal currentUser,
                                                @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id, currentUser.getId()));
    }
}