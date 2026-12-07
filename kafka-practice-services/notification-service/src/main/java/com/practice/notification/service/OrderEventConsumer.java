package com.practice.notification.service;

import com.practice.notification.event.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;


@Service
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);


    @KafkaListener( topics = "order-events", groupId = "notification-group")
    public void consumeOrderCreatedEvent(OrderCreatedEvent orderCreatedEvent, Acknowledgment acknowledgment){

        logger.info("Inside the consumer method, orderId : {} , Event Type: {}",
                orderCreatedEvent.orderId(), orderCreatedEvent.eventType());

        try {
            Thread.sleep(7000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Thread.interrupted();

        logger.info("The result of order {} data is {}", orderCreatedEvent.orderId(), acknowledgment);

    }
}
