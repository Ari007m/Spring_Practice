package com.practice.order.service;


import com.practice.order.entity.CustomerOrder;
import com.practice.order.event.InventoryResultEvent;
import com.practice.order.event.OrderCreatedEvent;
import com.practice.order.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private static final String TOPIC = "order-events";

    private final KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate;
    private final OrderRepository repository;

    public OrderEventProducer(KafkaTemplate<String, OrderCreatedEvent> kafkaTemplate, OrderRepository repository) {
        this.kafkaTemplate = kafkaTemplate;
        this.repository = repository;
    }

    public void publishOrderCreatedEvent(OrderCreatedEvent event) {

        kafkaTemplate.send(
                TOPIC,
                event.orderId(),
                event
        ).whenComplete((result, exception) -> {

            if (exception != null) {
                log.error("Failed to publish order event: {}",
                        event.orderId(), exception);
            } else {
                log.info(
                        "Order event published. OrderId: {}, Partition: {}, Offset: {}",
                        event.orderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            }
        });
    }

    @KafkaListener(
            topics = "inventory-events",
            groupId = "order-group"
    )
    public void consumeInventory(InventoryResultEvent event, Acknowledgment acknowledgment){
        log.info("Inside Inventory consumer in order service");

        CustomerOrder order = repository.findById(event.getOrderId()).orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus(event.getStatus());

        log.info("The result from inventory orderId: {}, Product Id: {}, status : {}, message: {}", event.getOrderId(),event.getProductId(),event.getStatus(), event.getMessage());

        acknowledgment.acknowledge();
    }
}

