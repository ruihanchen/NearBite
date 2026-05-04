package com.chendev.nearbite.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageDeliveryException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthInterceptor.class);

    private final JwtTokenProvider tokenProvider;

    public WebSocketAuthInterceptor(JwtTokenProvider tokenProvider) {
        this.tokenProvider = tokenProvider;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        if (StompCommand.CONNECT == accessor.getCommand()) {
            String token = extractToken(accessor);
            if (token != null) {
                if (tokenProvider.isBlacklisted(token)) {
                    log.warn("Blacklisted token used on WebSocket CONNECT");
                    throw new MessageDeliveryException("Token has been revoked");
                }

                UserPrincipal principal = tokenProvider.parseToken(token);
                if (principal != null) {
                    accessor.setUser(
                            new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
                }
            }
        }

        // STOMP broker doesn't enforce topic ownership; without this, any authenticated user could subscribe to
        // anyone's order updates
        if (StompCommand.SUBSCRIBE == accessor.getCommand()) {
            String destination = accessor.getDestination();
            if (destination != null && destination.startsWith("/topic/orders/")) {
                if (accessor.getUser() instanceof UsernamePasswordAuthenticationToken auth
                        && auth.getPrincipal() instanceof UserPrincipal principal) {
                    String topicUserId = destination.substring("/topic/orders/".length());
                    if (!topicUserId.equals(String.valueOf(principal.getId()))) {
                        throw new MessageDeliveryException("Cannot subscribe to another user's orders");
                    }
                } else {
                    throw new MessageDeliveryException("Not authenticated");
                }
            }
        }

        return message;
    }

    private String extractToken(StompHeaderAccessor accessor) {
        List<String> auth = accessor.getNativeHeader("Authorization");
        if (auth != null && !auth.isEmpty()) {
            String bearer = auth.get(0);
            if (bearer.startsWith("Bearer ")) {
                return bearer.substring(7);
            }
        }
        return null;
    }
}