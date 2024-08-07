package com.chendev.nearbite.integration;

import com.chendev.nearbite.IntegrationTestBase;
import com.chendev.nearbite.dto.request.PlaceOrderRequest;
import com.chendev.nearbite.entity.MenuItem;
import com.chendev.nearbite.entity.Restaurant;
import com.chendev.nearbite.entity.User;
import com.chendev.nearbite.entity.enums.UserRole;
import com.chendev.nearbite.repository.MenuItemRepository;
import com.chendev.nearbite.repository.RestaurantRepository;
import com.chendev.nearbite.repository.UserRepository;
import com.chendev.nearbite.service.CartService;
import com.chendev.nearbite.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

class BalanceConcurrencyTest extends IntegrationTestBase {

    @Autowired private OrderService orderService;
    @Autowired private CartService cartService;
    @Autowired private UserRepository userRepository;
    @Autowired private RestaurantRepository restaurantRepository;
    @Autowired private MenuItemRepository menuItemRepository;

    @Test
    void concurrentBalanceDeductionsNeverGoNegative() throws InterruptedException {
        String id = UUID.randomUUID().toString().substring(0, 8);

        User owner = new User();
        owner.setEmail("owner-conc-" + id + "@test.com");
        owner.setPassword("encoded");
        owner.setRole(UserRole.OWNER);
        owner = userRepository.save(owner);

        Restaurant restaurant = new Restaurant();
        restaurant.setName("Concurrency Test Restaurant");
        restaurant.setOwner(owner);
        restaurant = restaurantRepository.save(restaurant);

        MenuItem menuItem = new MenuItem();
        menuItem.setName("Test Item");
        menuItem.setPrice(new BigDecimal("20.00"));
        menuItem.setAvailable(true);
        menuItem.setRestaurant(restaurant);
        menuItem = menuItemRepository.save(menuItem);

        User customer = new User();
        customer.setEmail("customer-conc-" + id + "@test.com");
        customer.setPassword("encoded");
        customer.setRole(UserRole.CUSTOMER);
        customer.setBalance(new BigDecimal("100.00"));
        customer = userRepository.save(customer);

        Long userId = customer.getId();
        Long menuItemId = menuItem.getId();

        int threadCount = 10;
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch finish = new CountDownLatch(threadCount);
        AtomicInteger successes = new AtomicInteger();

        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                ready.countDown();
                try { start.await(); } catch (InterruptedException e) { return; }
                try {
                    // repopulate cart for each attempt, clearCart from another thread's success might have wiped it.
                    // updateQuantity uses PUT (overwrite), always results in quantity 1.
                    cartService.updateQuantity(userId, menuItemId, 1);

                    PlaceOrderRequest req = new PlaceOrderRequest();
                    req.setDeliveryAddress("123 Test St");
                    orderService.placeOrder(userId, req);
                    successes.incrementAndGet();
                } catch (Exception e) {
                    // failures are expected; only balance and success count matter
                } finally {
                    finish.countDown();
                }
            }).start();
        }

        ready.await();
        start.countDown();
        finish.await(10, TimeUnit.SECONDS);

        User reloaded = userRepository.findById(userId).orElseThrow();

        // hard safety property: balance never negative
        assertThat(reloaded.getBalance()).isGreaterThanOrEqualTo(BigDecimal.ZERO);

        // at most 5 orders can succeed ($100 / $20)
        assertThat(successes.get()).isLessThanOrEqualTo(5);

        // accounting identity: money is conserved
        BigDecimal expectedBalance = new BigDecimal("100.00")
                .subtract(new BigDecimal(successes.get()).multiply(new BigDecimal("20.00")));
        assertThat(reloaded.getBalance()).isEqualByComparingTo(expectedBalance);
    }
}