package com.practice.inventory.service;

import com.practice.inventory.dto.ReservationResponse;
import com.practice.inventory.entity.Product;
import com.practice.inventory.event.OrderCreatedEvent;
import com.practice.inventory.exception.InsufficientStockException;
import com.practice.inventory.exception.ProductNotFoundException;
import com.practice.inventory.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;

@Service
public class EventBasedServices {

    private final Logger logger = LoggerFactory.getLogger(EventBasedServices.class);
    private final ProductRepository repository;

    public EventBasedServices(ProductRepository repository) {
        this.repository = repository;
    }


    @KafkaListener(
            topics = "order-events",
            groupId = "inventory-group"
    )
    public ReservationResponse consumeOrder(OrderCreatedEvent event, Acknowledgment acknowledgment){

        logger.info("Inside the consume method of Inventory");

        Long productId = event.productId();
        Integer quantity = event.quantity();

        Product product = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getAvailableQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product " + productId);
        }

        product.setAvailableQuantity(product.getAvailableQuantity() - quantity);
        repository.save(product);

        logger.info("The product name: {}, And quantity: {}",product.getName(), product.getAvailableQuantity());

        acknowledgment.acknowledge();

        return new ReservationResponse(productId, quantity, product.getAvailableQuantity(), "RESERVED");
    }

}
