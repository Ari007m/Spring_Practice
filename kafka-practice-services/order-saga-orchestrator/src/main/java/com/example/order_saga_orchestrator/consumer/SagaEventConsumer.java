package com.example.order_saga_orchestrator.consumer;

import com.example.order_saga_orchestrator.dto.OrderCreatedEvent;
import com.example.order_saga_orchestrator.service.SagaOrchestratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class SagaEventConsumer {

    private final SagaOrchestratorService orchestratorService;

    @KafkaListener(
            topics = "order-events",
            groupId = "saga-orchestrator-group"
    )
    public void consumeOrderCreated(OrderCreatedEvent event, Acknowledgment acknowledgment) throws Exception {

        log.info(
                "OrderCreatedEvent received. OrderId: {}",
                event.orderId()
        );

        orchestratorService.startSaga(event);

        acknowledgment.acknowledge();

        log.info(
                "Saga started successfully for orderId: {}",
                event.orderId()
        );
    }
}