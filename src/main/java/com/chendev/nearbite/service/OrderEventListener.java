package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.event.OrderPlacedEvent;
import com.chendev.nearbite.dto.event.OrderStatusEvent;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class OrderEventListener {

    private final CartService cartService;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderEventListener(CartService cartService, SimpMessagingTemplate messagingTemplate) {
        this.cartService = cartService;
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener
    public void handleOrderPlaced(OrderPlacedEvent event) {
        cartService.clearCart(event.userId());
    }

    @TransactionalEventListener
    public void handleStatusChange(OrderStatusEvent event) {
        messagingTemplate.convertAndSend(
                "/topic/orders/" + event.userId(), event);
    }
}