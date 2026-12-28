package com.example.order_saga_orchestrator.dto;

import java.util.UUID;

public record ReserveInventoryCommand(
        UUID sagaId,
        Long orderId,
        Long productId,
        Integer quantity
) {}