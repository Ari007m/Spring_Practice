package com.example.order_saga_orchestrator.enums;

public enum Status {
    STARTED,
    IN_PROGRESS,
    COMPENSATING,
    COMPLETED,
    COMPENSATED,
    FAILED
}
