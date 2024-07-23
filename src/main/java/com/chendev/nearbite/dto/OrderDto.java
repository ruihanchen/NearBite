package com.chendev.nearbite.dto;

import com.chendev.nearbite.entity.Order;
import com.chendev.nearbite.entity.enums.OrderStatus;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
public class OrderDto {

    private Long id;
    private Long userId;
    private Long restaurantId;
    private String restaurantName;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String deliveryAddress;
    private LocalDateTime orderTime;
    private List<OrderItemInfo> items;

    @Data
    public static class OrderItemInfo {
        private Long menuItemId;
        private String name;
        private int quantity;
        private BigDecimal price;
    }

    public static OrderDto fromEntity(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setUserId(order.getUser().getId());
        dto.setRestaurantId(order.getRestaurant().getId());
        dto.setRestaurantName(order.getRestaurant().getName());
        dto.setStatus(order.getStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setDeliveryAddress(order.getDeliveryAddress());
        dto.setOrderTime(order.getOrderTime());

        dto.setItems(order.getItems().stream().map(item -> {
            OrderItemInfo info = new OrderItemInfo();
            info.setMenuItemId(item.getMenuItem().getId());
            info.setName(item.getMenuItem().getName());
            info.setQuantity(item.getQuantity());
            info.setPrice(item.getPrice());
            return info;
        }).collect(Collectors.toList()));

        return dto;
    }
}