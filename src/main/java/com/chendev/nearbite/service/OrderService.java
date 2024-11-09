package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.response.CartItemResponse;
import com.chendev.nearbite.dto.event.OrderPlacedEvent;
import com.chendev.nearbite.dto.event.OrderStatusEvent;
import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.dto.response.OrderResponse;
import com.chendev.nearbite.exception.BadRequestException;
import com.chendev.nearbite.exception.ConflictException;
import com.chendev.nearbite.exception.ForbiddenException;
import com.chendev.nearbite.exception.ResourceNotFoundException;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Order;
import com.chendev.nearbite.entity.OrderItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.OrderStatus;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.OrderRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;
    private final RestaurantRepository restaurantRepository;
    private final CartService cartService;
    private final ApplicationEventPublisher eventPublisher;
    private final TransactionTemplate transactionTemplate;

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuItemRepository,
                        UserRepository userRepository, RestaurantRepository restaurantRepository,
                        CartService cartService, ApplicationEventPublisher eventPublisher,
                        TransactionTemplate transactionTemplate) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
        this.restaurantRepository = restaurantRepository;
        this.cartService = cartService;
        this.eventPublisher = eventPublisher;
        this.transactionTemplate = transactionTemplate;
    }

    // no @Transactional: managed by TransactionTemplate to keep Redis I/O outside TX
    public OrderResponse placeOrder(Long userId, PlaceOrderRequest request) {
        if (request.getIdempotencyKey() != null) {
            Optional<Order> existing = orderRepository.findByIdempotencyKey(request.getIdempotencyKey());
            if (existing.isPresent()) {
                return OrderResponse.fromEntity(existing.get());
            }
        }

        List<CartItemResponse> cartItems = cartService.getCart(userId);
        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        try {
            return transactionTemplate.execute(status -> {
                User user = userRepository.findById(userId)
                        .orElseThrow(() -> new ResourceNotFoundException("User not found"));

                // batch load with restaurant eager-fetched to avoid N+1
                List<Long> menuItemIds = cartItems.stream()
                        .map(CartItemResponse::menuItemId)
                        .toList();
                Map<Long, MenuItem> menuItemMap = menuItemRepository.findAllByIdIn(menuItemIds)
                        .stream()
                        .collect(Collectors.toMap(MenuItem::getId, item -> item));

                if (menuItemMap.size() != menuItemIds.size()) {
                    throw new ResourceNotFoundException("One or more menu items not found");
                }

                // don't trust the cart layer, verify all items are from the same restaurant
                long restaurantCount = menuItemMap.values().stream()
                        .map(item -> item.getRestaurant().getId())
                        .distinct()
                        .count();
                if (restaurantCount != 1) {
                    throw new BadRequestException("Can only order from one restaurant at a time");
                }

                Restaurant restaurant = menuItemMap.values().iterator().next().getRestaurant();

                Order order = new Order();
                order.setUser(user);
                order.setRestaurant(restaurant);
                order.setStatus(OrderStatus.PLACED);
                order.setDeliveryAddress(request.getDeliveryAddress());
                order.setIdempotencyKey(request.getIdempotencyKey());
                order.setOrderTime(LocalDateTime.now());

                BigDecimal total = BigDecimal.ZERO;
                for (CartItemResponse cartItem : cartItems) {
                    MenuItem menuItem = menuItemMap.get(cartItem.menuItemId());

                    if (!menuItem.isAvailable()) {
                        throw new BadRequestException(menuItem.getName() + " is no longer available");
                    }

                    OrderItem orderItem = new OrderItem();
                    orderItem.setOrder(order);
                    orderItem.setMenuItem(menuItem);
                    orderItem.setQuantity(cartItem.quantity());
                    // lock in current price, order total shouldn't change if menu updates later
                    orderItem.setPrice(menuItem.getPrice());

                    order.getItems().add(orderItem);
                    total = total.add(menuItem.getPrice().multiply(BigDecimal.valueOf(cartItem.quantity())));
                }

                if (user.getBalance().compareTo(total) < 0) {
                    log.warn("Insufficient balance: userId={}, required={}, available={}", userId, total, user.getBalance());
                    throw new BadRequestException("Insufficient balance");
                }

                user.setBalance(user.getBalance().subtract(total));
                userRepository.save(user);

                order.setTotalAmount(total);
                Order saved = orderRepository.save(order);

                log.info("Order placed: orderId={}, userId={}, total={}", saved.getId(), userId, total);

                // fires after TX commit, if DB rolls back, cart stays intact
                eventPublisher.publishEvent(new OrderPlacedEvent(userId, restaurant.getOwner().getId()));

                return OrderResponse.fromEntity(saved);
            });
        } catch (DataIntegrityViolationException ex) {
            // race: two requests with same idempotency key, both passed the early check,
            // loser's TX rolled back on UNIQUE constraint, query back the winner's order
            if (request.getIdempotencyKey() != null) {
                return orderRepository.findByIdempotencyKey(request.getIdempotencyKey())
                        .map(existing -> {
                            log.info("Idempotency race recovered: key={}, orderId={}", request.getIdempotencyKey(), existing.getId());
                            return OrderResponse.fromEntity(existing);
                        })
                        .orElseThrow(() -> ex); // DIV wasn't from idempotency key, re-throw
            }
            throw ex;
        }
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId, Long userId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Not your order");
        }

        return OrderResponse.fromEntity(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getUserOrders(Long userId, int page, int size) {
        return orderRepository.findByUserIdOrderByOrderTimeDesc(userId, PageRequest.of(page, size))
                .map(OrderResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> getRestaurantOrders(Long restaurantId, Long ownerId, int page, int size) {
        Restaurant restaurant = restaurantRepository.findById(restaurantId)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found"));

        if (restaurant.getOwner() == null || !restaurant.getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Not your restaurant");
        }

        return orderRepository.findByRestaurantIdOrderByOrderTimeDesc(restaurantId, PageRequest.of(page, size))
                .map(OrderResponse::fromEntity);
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus, Long ownerId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (order.getRestaurant().getOwner() == null ||
                !order.getRestaurant().getOwner().getId().equals(ownerId)) {
            throw new ForbiddenException("Not your restaurant's order");
        }

        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new ConflictException("Cannot change status from " + order.getStatus() + " to " + newStatus);
        }

        if (newStatus == OrderStatus.CANCELLED) {
            refundOrder(order);
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderStatusEvent(
                orderId, oldStatus, newStatus, order.getUser().getId(),
                newStatus.isCustomerCancellable()));

        return OrderResponse.fromEntity(saved);
    }

    @Transactional
    public OrderResponse cancelOrder(Long orderId, Long userId) {
        Order order = orderRepository.findWithDetailsById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id: " + orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Not your order");
        }

        // customers can only cancel before the restaurant starts working on it
        if (!order.getStatus().isCustomerCancellable()) {
            throw new ConflictException("Cannot cancel order in " + order.getStatus() + " status");
        }

        refundOrder(order);

        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = OrderStatus.CANCELLED;
        order.setStatus(newStatus);
        Order saved = orderRepository.save(order);

        log.info("Order cancelled: orderId={}, userId={}, refund={}", orderId, userId, order.getTotalAmount());

        eventPublisher.publishEvent(new OrderStatusEvent(
                orderId, oldStatus, newStatus, userId,
                newStatus.isCustomerCancellable()));

        return OrderResponse.fromEntity(saved);
    }

    private void refundOrder(Order order) {
        User customer = order.getUser();
        customer.setBalance(customer.getBalance().add(order.getTotalAmount()));
        userRepository.save(customer);
    }
}