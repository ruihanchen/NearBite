package com.chendev.nearbite.service.impl;

import com.chendev.nearbite.dto.CartItemDto;
import com.chendev.nearbite.dto.OrderDto;
import com.chendev.nearbite.dto.OrderStatusUpdate;
import com.chendev.nearbite.dto.PlaceOrderRequest;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.model.MenuItem;
import com.chendev.nearbite.model.Order;
import com.chendev.nearbite.model.OrderItem;
import com.chendev.nearbite.model.User;
import com.chendev.nearbite.model.enums.OrderStatus;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.service.CartService;
import com.chendev.nearbite.service.OrderService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final CartService cartService;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderServiceImpl(OrderRepository orderRepository, MenuItemRepository menuItemRepository,
                            UserRepository userRepository, RestaurantRepository restaurantRepository,
                            CartService cartService, SimpMessagingTemplate messagingTemplate) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.cartService = cartService;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderRequest request) {
        List<CartItemDto> cartItems = cartService.getCart(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // grab restaurant from the first item
        MenuItem firstItem = menuItemRepository.findById(cartItems.get(0).getMenuItemId())
                .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));

        Order order = new Order();
        order.setUser(user);
        order.setRestaurant(firstItem.getRestaurant());
        order.setStatus(OrderStatus.PLACED);
        order.setDeliveryAddress(request.getDeliveryAddress());
        order.setOrderTime(LocalDateTime.now());

        BigDecimal total = BigDecimal.ZERO;
        for (CartItemDto cartItem : cartItems) {
            MenuItem menuItem = menuItemRepository.findById(cartItem.getMenuItemId())
                    .orElseThrow(() -> new ResourceNotFoundException("Menu item not found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setPrice(menuItem.getPrice());

            order.getItems().add(orderItem);
            total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
        }

        order.setTotalAmount(total);
        Order saved = orderRepository.save(order);

        cartService.clearCart(userId);

        return OrderDto.fromEntity(saved);
    }

    @Override
    public OrderDto getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        // only let the customer who placed it see it
        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not your order");
        }

        return OrderDto.fromEntity(order);
    }

    @Override
    public List<OrderDto> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId)
                .stream()
                .map(OrderDto::fromEntity)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public List<OrderDto> getRestaurantOrders(Long restaurantId, Long ownerId) {
        // make sure this owner actually owns the restaurant
        restaurantRepository.findById(restaurantId).ifPresent(r -> {
            if (r.getOwner() == null || !r.getOwner().getId().equals(ownerId)) {
                throw new RuntimeException("Not your restaurant");
            }
        });

        return orderRepository.findByRestaurantId(restaurantId)
                .stream()
                .map(OrderDto::fromEntity)
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public OrderDto updateOrderStatus(Long orderId, OrderStatus newStatus, Long ownerId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        // only the restaurant owner can update status
        if (!order.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new RuntimeException("Not your restaurant's order");
        }

        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new RuntimeException("Cannot change status from " + order.getStatus() + " to " + newStatus);
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);

        // push status update to the customer
        messagingTemplate.convertAndSend(
                "/topic/orders/" + order.getUser().getId(),
                new OrderStatusUpdate(orderId, oldStatus, newStatus)
        );

        return OrderDto.fromEntity(saved);
    }

    @Override
    public OrderDto cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new RuntimeException("Not your order");
        }

        if (!order.getStatus().canTransitionTo(OrderStatus.CANCELLED)) {
            throw new RuntimeException("Cannot cancel order in " + order.getStatus() + " status");
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        Order saved = orderRepository.save(order);

        messagingTemplate.convertAndSend(
                "/topic/orders/" + userId,
                new OrderStatusUpdate(orderId, oldStatus, OrderStatus.CANCELLED)
        );

        return OrderDto.fromEntity(saved);
    }
}