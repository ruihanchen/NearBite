package com.chendev.nearbite.service;

import com.chendev.nearbite.dto.event.OrderPlacedEvent;
import com.chendev.nearbite.dto.event.OrderStatusEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

// all handlers fire after TX commit (@TransactionalEventListener default); side-effects are best-effort
@Component
public class OrderEventListener {

    private static final Logger log = LoggerFactory.getLogger(OrderEventListener.class);

    private final CartService cartService;
    private final SimpMessagingTemplate messagingTemplate;

    public OrderEventListener(CartService cartService, SimpMessagingTemplate messagingTemplate) {
        this.cartService = cartService;
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleOrderPlaced(OrderPlacedEvent event) {
        try {
            cartService.clearCart(event.userId());
        } catch (Exception ex) {
            log.warn("Failed to clear cart after order: userId={}", event.userId(), ex);
        }

        // notify owner so their dashboard refreshes
        try {
            messagingTemplate.convertAndSend("/topic/orders/" + event.ownerId(), "NEW_ORDER");
        } catch (Exception ex) {
            log.warn("Failed to notify owner: ownerId={}", event.ownerId(), ex);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleStatusChange(OrderStatusEvent event) {
        try {
            messagingTemplate.convertAndSend("/topic/orders/" + event.userId(), event);
        } catch (Exception ex) {
            log.warn("Failed to push WS update: orderId={}", event.orderId(), ex);
        }
    }
}