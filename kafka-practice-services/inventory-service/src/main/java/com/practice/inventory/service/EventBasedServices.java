package com.practice.inventory.service;

import com.practice.inventory.event.InventoryResultEvent;
import com.practice.inventory.dto.ReservationResponse;
import com.practice.inventory.entity.Product;
import com.practice.inventory.event.OrderCreatedEvent;
import com.practice.inventory.exception.InsufficientStockException;
import com.practice.inventory.exception.ProductNotFoundException;
import com.practice.inventory.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class EventBasedServices {

    private final Logger logger = LoggerFactory.getLogger(EventBasedServices.class);
    private final ProductRepository repository;

    private static final String TOPIC = "inventory-events";

    private final KafkaTemplate<String, InventoryResultEvent> kafkaTemplate;

    public EventBasedServices(ProductRepository repository, KafkaTemplate<String, InventoryResultEvent> kafkaTemplate) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }


    @KafkaListener(
            topics = "order-events",
            groupId = "inventory-group"
    )
    public void consumeOrder(OrderCreatedEvent event, Acknowledgment acknowledgment){

        logger.info("Inside the consume method of Inventory");

        Long productId = event.productId();
        Integer quantity = event.quantity();

        Product product = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getAvailableQuantity() < quantity) {
            publishInventoryDetails(new InventoryResultEvent(Long.parseLong(event.orderId()), productId, "REJECTED", "Reservation Failed", LocalDateTime.now()));
            throw new InsufficientStockException("Insufficient stock for product " + productId);
        }

        product.setAvailableQuantity(product.getAvailableQuantity() - quantity);
        repository.save(product);

        logger.info("The product name: {}, And quantity: {}",product.getName(), product.getAvailableQuantity());

        acknowledgment.acknowledge();

        publishInventoryDetails(new InventoryResultEvent(Long.parseLong(event.orderId()), productId, "RESERVED", "Reserved Successfully", LocalDateTime.now()));
    }


    public void publishInventoryDetails(InventoryResultEvent inventoryResultEvent){

        logger.info("Inside a inventory publisher");

        kafkaTemplate.send(
                TOPIC,
                inventoryResultEvent.getOrderId().toString(),
                inventoryResultEvent
        ).whenComplete((result, exception) -> {

            if (exception != null) {
                logger.error("Failed to publish order event: {}",
                        inventoryResultEvent.getOrderId(), exception);
            } else {
                logger.info(
                        "Order event published. OrderId: {}, Partition: {}, Offset: {}",
                        inventoryResultEvent.getOrderId(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            }
        });
    }

}
