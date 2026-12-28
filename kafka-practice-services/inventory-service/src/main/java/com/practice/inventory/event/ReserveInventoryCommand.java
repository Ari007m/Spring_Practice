package com.practice.inventory.event;

import java.util.UUID;

public record ReserveInventoryCommand(
        UUID sagaId,
        Long orderId,
        Long productId,
        Integer quantity
) {}