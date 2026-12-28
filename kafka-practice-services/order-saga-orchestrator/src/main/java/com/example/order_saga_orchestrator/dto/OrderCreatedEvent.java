package com.example.order_saga_orchestrator.dto;

import java.time.Instant;

public record OrderCreatedEvent(
        String orderId,
        String eventType,
        String email,
        Long productId,
        Integer quantity,
        Instant occurredAt
) {}