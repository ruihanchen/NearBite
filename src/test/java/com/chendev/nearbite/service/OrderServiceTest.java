package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.event.OrderStatusEvent;
import com.chendev.nearbite.dto.response.OrderResponse;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.exception.ForbiddenException;
import com.chendev.nearbite.entity.Order;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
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

    private OrderService orderService;

    // explicit construction: if OrderService gains a new parameter, this fails to compile
    // rather than silently injecting null via @InjectMocks
    @BeforeEach
    void setUp() {
        orderService = new OrderService(
                orderRepository, menuItemRepository, userRepository,
                restaurantRepository, cartService, eventPublisher, transactionTemplate);
    }

    //cancelOrder

    @Test
    void cancelOrderShouldRefundAndPublishEvent() {
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        OrderResponse response = orderService.cancelOrder(1L, 1L);

        assertThat(response.getStatus()).isEqualTo("CANCELLED");
        //50 + 20 = 70 (refunded)
        assertThat(customer.getBalance()).isEqualByComparingTo(new BigDecimal("70.00"));
        verify(userRepository).save(customer);

        ArgumentCaptor<OrderStatusEvent> captor = ArgumentCaptor.forClass(OrderStatusEvent.class);
        verify(eventPublisher).publishEvent(captor.capture());
        OrderStatusEvent event = captor.getValue();
        assertThat(event.orderId()).isEqualTo(1L);
        assertThat(event.oldStatus()).isEqualTo(OrderStatus.PLACED);
        assertThat(event.newStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(event.userId()).isEqualTo(1L);
        assertThat(event.canCancel()).isFalse();
    }

    @Test
    void cancelOrderShouldFailWhenNotYourOrder() {
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, 999L))
                .isInstanceOf(ForbiddenException.class);
    }

    @ParameterizedTest
    @EnumSource(mode = EnumSource.Mode.EXCLUDE, names = "PLACED")
    void cancelOrderShouldFailForNonPlacedStatus(OrderStatus status) {
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, status, new BigDecimal("20.00"));

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.cancelOrder(1L, 1L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Cannot cancel");
    }

    //updateOrderStatus

    @Test
    void updateStatusShouldTransitionAndPublishEvent() {
        User owner = buildOwner(2L);
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));
        order.getRestaurant().setOwner(owner);

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        OrderResponse response = orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED, 2L);

        assertThat(response.getStatus()).isEqualTo("CONFIRMED");
        verify(eventPublisher).publishEvent(any(OrderStatusEvent.class));
    }

    @Test
    void updateStatusShouldFailWhenNotYourRestaurant() {
        User owner = buildOwner(2L);
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));
        order.getRestaurant().setOwner(owner);

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, OrderStatus.CONFIRMED, 999L))
                .isInstanceOf(ForbiddenException.class);
    }

    @Test
    void updateStatusShouldFailOnInvalidTransition() {
        User owner = buildOwner(2L);
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));
        order.getRestaurant().setOwner(owner);

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.updateOrderStatus(1L, OrderStatus.DELIVERED, 2L))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Cannot change status");
    }

    @Test
    void updateStatusShouldRefundWhenCancelledByOwner() {
        User owner = buildOwner(2L);
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));
        order.getRestaurant().setOwner(owner);

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        orderService.updateOrderStatus(1L, OrderStatus.CANCELLED, 2L);

        //50 + 20 = 70 (refunded)
        assertThat(customer.getBalance()).isEqualByComparingTo(new BigDecimal("70.00"));
        verify(userRepository).save(customer);
    }

    //getOrderById

    @Test
    void getOrderByIdShouldFailWhenNotYourOrder() {
        User customer = buildCustomer(1L, new BigDecimal("50.00"));
        Order order = buildOrder(1L, customer, OrderStatus.PLACED, new BigDecimal("20.00"));

        when(orderRepository.findWithDetailsById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.getOrderById(1L, 999L))
                .isInstanceOf(ForbiddenException.class);
    }

    //helpers

    private User buildCustomer(Long id, BigDecimal balance) {
        User user = new User();
        user.setId(id);
        user.setBalance(balance);
        user.setRole(UserRole.CUSTOMER);
        return user;
    }

    private User buildOwner(Long id) {
        User user = new User();
        user.setId(id);
        user.setRole(UserRole.OWNER);
        return user;
    }

    private Restaurant buildRestaurant() {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(1L);
        restaurant.setName("Test Restaurant");
        return restaurant;
    }

    private Order buildOrder(Long id, User customer, OrderStatus status, BigDecimal total) {
        Order order = new Order();
        order.setId(id);
        order.setUser(customer);
        order.setRestaurant(buildRestaurant());
        order.setStatus(status);
        order.setTotalAmount(total);
        order.setDeliveryAddress("123 Test St");
        order.setOrderTime(LocalDateTime.now());
        return order;
    }
}