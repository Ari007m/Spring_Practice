package com.practice.inventory.event;

import java.util.UUID;
import java.time.LocalDateTime;

public record InventoryRejectedEvent(
        UUID sagaId,
        Long orderId,
        Long productId,
        String reason,
        LocalDateTime occurredAt
) {}
