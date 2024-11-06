package com.chendev.nearbite.dto.response;

import com.chendev.nearbite.entity.Order;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderResponse {

    private Long id;
    private Long userId;
    private Long restaurantId;
    private String restaurantName;
    private String status;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private LocalDateTime orderTime;
    private List<OrderItemInfo> items;
    private List<String> validTransitions;
    private boolean canCancel;

    @Data
    public static class OrderItemInfo {
        private Long menuItemId;
        private String name;
        private int quantity;
        private BigDecimal price;
    }

    public static OrderResponse fromEntity(Order order) {
        OrderResponse dto = new OrderResponse();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setRestaurantId(order.getRestaurant().getId());
        dto.setRestaurantName(order.getRestaurant().getName());
        dto.setStatus(order.getStatus().name());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setOrderTime(order.getOrderTime());
        dto.setValidTransitions(order.getStatus().validTransitions());
        // owner uses validTransitions dropdown, customer uses canCancel button
        dto.setCanCancel(order.getStatus().isCustomerCancellable());

        dto.setItems(order.getItems().stream().map(item -> {
            OrderItemInfo info = new OrderItemInfo();
            info.setMenuItemId(item.getMenuItem().getId());
            info.setName(item.getMenuItem().getName());
            info.setQuantity(item.getQuantity());
            info.setPrice(item.getPrice());
            return info;
        }).toList());

        return dto;
    }
}