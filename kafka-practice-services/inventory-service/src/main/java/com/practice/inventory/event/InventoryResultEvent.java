package com.practice.inventory.event;

import java.time.LocalDateTime;

public class InventoryResultEvent {

    private Long orderId;
    private Long productId;
    private String status;
    private String message;
    private LocalDateTime occurredAt;

    // Constructors
    public InventoryResultEvent() {
    }

    public InventoryResultEvent(Long orderId, Long productId,
                                String status, String message,
                                LocalDateTime occurredAt) {
        this.orderId = orderId;
        this.productId = productId;
        this.status = status;
        this.message = message;
        this.occurredAt = occurredAt;
    }

    // Getters and Setters
    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}