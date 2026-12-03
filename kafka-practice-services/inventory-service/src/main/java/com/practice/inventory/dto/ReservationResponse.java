package com.practice.inventory.dto;

public record ReservationResponse(Long productId, Integer reservedQuantity, Integer remainingQuantity, String status) {}
