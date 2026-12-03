package com.practice.order.dto;

import java.time.LocalDateTime;

public record OrderResponse(Long id, Long productId, Integer quantity, String customerEmail,
                            String status, LocalDateTime createdAt) {}
