package com.chendev.nearbite.integration;

import com.chendev.nearbite.IntegrationTestBase;
import com.chendev.nearbite.dto.request.AddToCartRequest;
import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.dto.response.OrderResponse;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.service.CartService;
import com.chendev.nearbite.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrderFlowTest extends IntegrationTestBase {

    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserRepository userRepository;
    @Autowired private RestaurantRepository restaurantRepository;
    @Autowired private MenuItemRepository menuItemRepository;

    private User customer;
    private User owner;
    private Long orderId;

    @BeforeEach
    void setUp() {
        String id = UUID.randomUUID().toString().substring(0, 8);

        owner = new User();
        owner.setEmail("owner-" + id + "@test.com");
        owner.setPassword("encoded");
        owner.setRole(UserRole.OWNER);
        owner = userRepository.save(owner);

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setOwner(owner);
        restaurant = restaurantRepository.save(restaurant);

        MenuItem menuItem = new MenuItem();
        menuItem.setName("Test Burger");
        menuItem.setPrice(new BigDecimal("20.00"));
        menuItem.setAvailable(true);
        menuItem.setRestaurant(restaurant);
        menuItemRepository.save(menuItem);

        customer = new User();
        customer.setEmail("customer-" + id + "@test.com");
        customer.setPassword("encoded");
        customer.setRole(UserRole.CUSTOMER);
        customer.setBalance(new BigDecimal("100.00"));
        customer = userRepository.save(customer);

        AddToCartRequest cartRequest = new AddToCartRequest();
        cartRequest.setMenuItemId(menuItem.getId());
        cartRequest.setQuantity(1);
        cartService.addToCart(customer.getId(), cartRequest);

        PlaceOrderRequest orderRequest = new PlaceOrderRequest();
        orderRequest.setDeliveryAddress("123 Test St");
        OrderResponse response = orderService.placeOrder(customer.getId(), orderRequest);
        orderId = response.getId();
    }

    @Test
    void cancelOrderRefundsBalance() {
        orderService.cancelOrder(orderId, customer.getId());

        User reloaded = userRepository.findById(customer.getId()).orElseThrow();
        assertThat(reloaded.getBalance()).isEqualByComparingTo(new BigDecimal("100.00"));
    }

    @Test
    void ownerCanConfirmPlacedOrder() {
        OrderResponse response = orderService.updateOrderStatus(orderId, OrderStatus.CONFIRMED, owner.getId());

        assertThat(response.getStatus()).isEqualTo("CONFIRMED");
    }

    @Test
    void invalidTransitionIsRejected() {
        assertThatThrownBy(() ->
                orderService.updateOrderStatus(orderId, OrderStatus.DELIVERED, owner.getId()))
                .isInstanceOf(ConflictException.class);
    }
}