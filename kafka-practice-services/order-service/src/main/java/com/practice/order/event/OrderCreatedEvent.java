package com.practice.order.event;

import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String eventType,
        String email,
        Long productId,
        Integer quantity,
        Instant occurredAt
) {}
