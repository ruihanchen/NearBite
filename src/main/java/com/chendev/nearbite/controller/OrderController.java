package com.chendev.nearbite.controller;

import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.dto.response.OrderResponse;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.security.UserPrincipal;
import com.chendev.nearbite.service.OrderService;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@Validated
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> placeOrder(@AuthenticationPrincipal UserPrincipal currentUser,
                                                    @Valid @RequestBody PlaceOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(orderService.placeOrder(currentUser.getId(), request));
    }

    @GetMapping
    public ResponseEntity<Page<OrderResponse>> getMyOrders(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(orderService.getUserOrders(currentUser.getId(), page, size));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@AuthenticationPrincipal UserPrincipal currentUser,
                                                      @PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id, currentUser.getId()));
    }

    @GetMapping("/restaurant/{restaurantId}")
    public ResponseEntity<Page<OrderResponse>> getRestaurantOrders(
            @AuthenticationPrincipal UserPrincipal currentUser,
            @PathVariable Long restaurantId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "50") @Min(1) @Max(100) int size) {
        return ResponseEntity.ok(orderService.getRestaurantOrders(restaurantId, currentUser.getId(), page, size));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@AuthenticationPrincipal UserPrincipal currentUser,
                                                      @PathVariable Long id,
                                                      @RequestParam OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status, currentUser.getId()));
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(@AuthenticationPrincipal UserPrincipal currentUser,
                                                     @PathVariable Long id) {
        return ResponseEntity.ok(orderService.cancelOrder(id, currentUser.getId()));
    }
}