package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.CartItemDto;
import com.chendev.nearbite.dto.event.OrderPlacedEvent;
import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionCallback;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private MenuItemRepository menuItemRepository;
    @Mock private UserRepository userRepository;
    @Mock private RestaurantRepository restaurantRepository;
    @Mock private CartService cartService;
    @Mock private ApplicationEventPublisher eventPublisher;
    @Mock private TransactionTemplate transactionTemplate;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        // make TransactionTemplate just execute the callback directly
        lenient().when(transactionTemplate.execute(any())).thenAnswer(invocation -> {
            TransactionCallback<?> callback = invocation.getArgument(0);
            return callback.doInTransaction(null);
        });
    }

    @Test
    void placeOrderShouldFailWithEmptyCart() {
        when(cartService.getCart(1L)).thenReturn(new ArrayList<>());

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                orderService.placeOrder(1L, request));
        assertEquals("Cart is empty", ex.getMessage());
    }

    @Test
    void placeOrderShouldFailWithUnavailableItem() {
        MenuItem menuItem = buildMenuItem(10L, "Sold Out Burrito", new BigDecimal("12.00"), false);

        CartItemDto cartItem = new CartItemDto();
        cartItem.setMenuItemId(10L);
        cartItem.setQuantity(1);
        cartItem.setPrice(new BigDecimal("12.00"));

        when(cartService.getCart(1L)).thenReturn(List.of(cartItem));
        when(userRepository.findById(1L)).thenReturn(Optional.of(buildUser(1L, new BigDecimal("100.00"))));
        when(menuItemRepository.findAllById(List.of(10L))).thenReturn(List.of(menuItem));

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                orderService.placeOrder(1L, request));
        assertTrue(ex.getMessage().contains("no longer available"));
    }

    @Test
    void placeOrderShouldFailWithInsufficientBalance() {
        MenuItem menuItem = buildMenuItem(10L, "Expensive Steak", new BigDecimal("20.00"), true);

        CartItemDto cartItem = new CartItemDto();
        cartItem.setMenuItemId(10L);
        cartItem.setQuantity(1);
        cartItem.setPrice(new BigDecimal("20.00"));

        when(cartService.getCart(1L)).thenReturn(List.of(cartItem));
        when(userRepository.findById(1L)).thenReturn(Optional.of(buildUser(1L, new BigDecimal("5.00"))));
        when(menuItemRepository.findAllById(List.of(10L))).thenReturn(List.of(menuItem));

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        BadRequestException ex = assertThrows(BadRequestException.class, () ->
                orderService.placeOrder(1L, request));
        assertTrue(ex.getMessage().contains("Insufficient balance"));
    }

    @Test
    void placeOrderShouldDeductBalanceAndPublishEvent() {
        MenuItem menuItem = buildMenuItem(10L, "Test Burrito", new BigDecimal("10.50"), true);

        CartItemDto cartItem = new CartItemDto();
        cartItem.setMenuItemId(10L);
        cartItem.setQuantity(2);
        cartItem.setPrice(new BigDecimal("10.50"));

        User user = buildUser(1L, new BigDecimal("100.00"));

        when(cartService.getCart(1L)).thenReturn(List.of(cartItem));
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(menuItemRepository.findAllById(List.of(10L))).thenReturn(List.of(menuItem));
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
        verify(eventPublisher).publishEvent(any(OrderPlacedEvent.class));
    }

    private User buildUser(Long id, BigDecimal balance) {
        User user = new User();
        user.setId(id);
        user.setBalance(balance);
        user.setRole(UserRole.CUSTOMER);
        return user;
    }

    private MenuItem buildMenuItem(Long id, String name, BigDecimal price, boolean available) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);

        MenuItem item = new MenuItem();
        item.setId(id);
        item.setName(name);
        item.setPrice(price);
        item.setAvailable(available);
        item.setRestaurant(restaurant);
        return item;
    }
}