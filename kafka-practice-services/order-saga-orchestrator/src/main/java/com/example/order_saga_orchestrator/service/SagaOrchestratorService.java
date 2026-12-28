package com.example.order_saga_orchestrator.service;

import com.example.order_saga_orchestrator.dto.OrderCreatedEvent;
import com.example.order_saga_orchestrator.dto.ReserveInventoryCommand;
import com.example.order_saga_orchestrator.entity.SagaInstance;
import com.example.order_saga_orchestrator.enums.Status;
import com.example.order_saga_orchestrator.enums.Steps;
import com.example.order_saga_orchestrator.repository.SagaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class SagaOrchestratorService {

    private final SagaRepository sagaRepository;

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void startSaga(OrderCreatedEvent event) throws Exception {

        Long orderId = Long.parseLong(event.orderId());

        // Check whether this order already has a Saga
        SagaInstance saga = sagaRepository
                .findByOrderId(orderId)
                .orElse(null);

        // Create Saga if it does not exist
        if (saga == null) {

            UUID sagaId = UUID.randomUUID();

            saga = new SagaInstance();

            saga.setSagaId(sagaId);
            saga.setOrderId(orderId);
            saga.setCurrentStep(Steps.INVENTORY);
            saga.setStatus(Status.IN_PROGRESS);

            saga.setCreatedAt(LocalDateTime.now());
            saga.setUpdatedAt(LocalDateTime.now());

            sagaRepository.save(saga);
        }

        // Do not restart a Saga that has already moved forward
        if (saga.getCurrentStep() != Steps.INVENTORY ||
                saga.getStatus() != Status.IN_PROGRESS) {
            return;
        }

        // Create inventory command
        ReserveInventoryCommand command = new ReserveInventoryCommand(
                        saga.getSagaId(),
                        orderId,
                        event.productId(),
                        event.quantity()
                );

        // Publish command to Kafka
        kafkaTemplate.send(
                "inventory-commands",
                orderId.toString(),
                command
        ).get(10, TimeUnit.SECONDS);
    }
}