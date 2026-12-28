package com.practice.inventory.event;

import java.time.LocalDateTime;

import java.util.UUID;

public record InventoryReservedEvent(
        UUID sagaId,
        Long orderId,
        Long productId,
        Integer quantity,
        LocalDateTime occurredAt
) {}