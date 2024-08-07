package com.chendev.nearbite.integration;

import com.chendev.nearbite.IntegrationTestBase;
import com.chendev.nearbite.dto.request.AddToCartRequest;
import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.dto.response.OrderResponse;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Order;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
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

class PlaceOrderTest extends IntegrationTestBase {

    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserRepository userRepository;
    @Autowired private RestaurantRepository restaurantRepository;
    @Autowired private MenuItemRepository menuItemRepository;
    @Autowired private OrderRepository orderRepository;

    private User customer;
    private MenuItem menuItem;

    @BeforeEach
    void setUp() {
        String id = UUID.randomUUID().toString().substring(0, 8);

        User owner = new User();
        owner.setEmail("owner-" + id + "@test.com");
        owner.setPassword("encoded");
        owner.setRole(UserRole.OWNER);
        owner = userRepository.save(owner);

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Test Restaurant");
        restaurant.setOwner(owner);
        restaurant = restaurantRepository.save(restaurant);

        menuItem = new MenuItem();
        menuItem.setName("Test Burger");
        menuItem.setPrice(new BigDecimal("10.00"));
        menuItem.setAvailable(true);
        menuItem.setRestaurant(restaurant);
        menuItem = menuItemRepository.save(menuItem);

        customer = new User();
        customer.setEmail("customer-" + id + "@test.com");
        customer.setPassword("encoded");
        customer.setRole(UserRole.CUSTOMER);
        customer.setBalance(new BigDecimal("100.00"));
        customer = userRepository.save(customer);
    }

    @Test
    void placeOrderDeductsBalanceCreatesOrderAndClearsCart() {
        addToCart(menuItem.getId(), 2);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");
        OrderResponse response = orderService.placeOrder(customer.getId(), request);

        assertThat(response.getStatus()).isEqualTo("PLACED");
        assertThat(response.getTotalAmount()).isEqualByComparingTo(new BigDecimal("20.00"));

        // balance deducted in DB (not just in-memory)
        User reloaded = userRepository.findById(customer.getId()).orElseThrow();
        assertThat(reloaded.getBalance()).isEqualByComparingTo(new BigDecimal("80.00"));

        // price snapshotted from menu at order time, not from cart
        Order order = orderRepository.findWithDetailsById(response.getId()).orElseThrow();
        assertThat(order.getItems()).hasSize(1);
        assertThat(order.getItems().get(0).getPrice()).isEqualByComparingTo(new BigDecimal("10.00"));

        // event fires after commit, so a rolled-back order leaves the cart intact; this test verifies the happy path
        assertThat(cartService.getCart(customer.getId())).isEmpty();
    }

    @Test
    void placeOrderWithEmptyCartFails() {
        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        assertThatThrownBy(() -> orderService.placeOrder(customer.getId(), request))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void placeOrderWithInsufficientBalanceRollsBack() {
        customer.setBalance(new BigDecimal("5.00"));
        userRepository.save(customer);

        addToCart(menuItem.getId(), 2);

        PlaceOrderRequest request = new PlaceOrderRequest();
        request.setDeliveryAddress("123 Test St");

        assertThatThrownBy(() -> orderService.placeOrder(customer.getId(), request))
                .isInstanceOf(BadRequestException.class);

        // balance unchanged: transaction rolled back
        User reloaded = userRepository.findById(customer.getId()).orElseThrow();
        assertThat(reloaded.getBalance()).isEqualByComparingTo(new BigDecimal("5.00"));
    }

    private void addToCart(Long menuItemId, int quantity) {
        AddToCartRequest cartRequest = new AddToCartRequest();
        cartRequest.setMenuItemId(menuItemId);
        cartRequest.setQuantity(quantity);
        cartService.addToCart(customer.getId(), cartRequest);
    }
}