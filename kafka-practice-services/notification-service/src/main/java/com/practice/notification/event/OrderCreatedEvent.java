package com.practice.notification.event;

import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String eventType,
        Instant occurredAt
) {}
