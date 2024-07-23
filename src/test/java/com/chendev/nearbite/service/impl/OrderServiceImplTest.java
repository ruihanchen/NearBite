package com.chendev.nearbite.service.impl;

import com.chendev.nearbite.dto.CartItemDto;
import com.chendev.nearbite.dto.PlaceOrderRequest;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.service.CartService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock private OrderRepository orderRepository;
    @Mock private MenuItemRepository menuItemRepository;
    @Mock private UserRepository userRepository;
    @Mock private RestaurantRepository restaurantRepository;
    @Mock private CartService cartService;
    @Mock private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void placeOrderShouldFailWithEmptyCart() {
        when(cartService.getCart(1L)).thenReturn(new ArrayList<>());

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(1L, request);
        });
        assertEquals("Cart is empty", ex.getMessage());
    }

    @Test
    void placeOrderShouldFailWithInsufficientBalance() {
        // setup: user has $5 but cart total is $20
        User user = new User();
        user.setId(1L);
        user.setBalance(new BigDecimal("5.00"));
        user.setRole(UserRole.CUSTOMER);

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);

        MenuItem menuItem = new MenuItem();
        menuItem.setId(10L);
        menuItem.setPrice(new BigDecimal("20.00"));
        menuItem.setRestaurant(restaurant);

        CartItemDto cartItem = new CartItemDto();
        cartItem.setMenuItemId(10L);
        cartItem.setQuantity(1);
        cartItem.setPrice(new BigDecimal("20.00"));

        when(cartService.getCart(1L)).thenReturn(List.of(cartItem));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(menuItem));

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            orderService.placeOrder(1L, request);
        });
        assertTrue(ex.getMessage().contains("Insufficient balance"));
    }

    @Test
    void placeOrderShouldDeductBalance() {
        User user = new User();
        user.setId(1L);
        user.setBalance(new BigDecimal("100.00"));
        user.setRole(UserRole.CUSTOMER);

        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);

        MenuItem menuItem = new MenuItem();
        menuItem.setId(10L);
        menuItem.setName("Test Burrito");
        menuItem.setPrice(new BigDecimal("10.50"));
        menuItem.setRestaurant(restaurant);

        CartItemDto cartItem = new CartItemDto();
        cartItem.setMenuItemId(10L);
        cartItem.setQuantity(2);
        cartItem.setPrice(new BigDecimal("10.50"));

        when(cartService.getCart(1L)).thenReturn(List.of(cartItem));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(menuItemRepository.findById(10L)).thenReturn(Optional.of(menuItem));
        when(orderRepository.save(any())).thenAnswer(i -> {
            var order = i.getArgument(0, com.chendev.nearbite.entity.Order.class);
            order.setId(1L);
            return order;
        });

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        orderService.placeOrder(1L, request);

        // 100 - (10.50 * 2) = 79.00
        assertEquals(new BigDecimal("79.00"), user.getBalance());
        verify(userRepository).save(user);
    }
}