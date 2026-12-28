package com.example.order_saga_orchestrator.entity;

import com.example.order_saga_orchestrator.enums.Status;
import com.example.order_saga_orchestrator.enums.Steps;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "saga_instances")
@Getter
@Setter
public class SagaInstance {

    @Id
    private UUID sagaId;

    @Column(nullable = false, unique = true)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    private Steps currentStep;

    @Enumerated(EnumType.STRING)
    private Status status;

    private String failureReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}