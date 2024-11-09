package com.chendev.nearbite.dto.event;

public record OrderPlacedEvent(Long userId, Long ownerId) {}