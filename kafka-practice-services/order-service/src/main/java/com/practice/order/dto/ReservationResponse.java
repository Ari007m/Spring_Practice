package com.practice.order.dto;

public record ReservationResponse(Long productId, Integer reservedQuantity,
                                   Integer remainingQuantity, String status) {}
