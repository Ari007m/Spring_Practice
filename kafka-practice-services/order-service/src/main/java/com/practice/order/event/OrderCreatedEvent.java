package com.practice.order.event;

import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String eventType,
        Instant occurredAt
) {}
