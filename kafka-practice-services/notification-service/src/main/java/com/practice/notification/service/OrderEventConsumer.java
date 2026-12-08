package com.practice.notification.service;

import com.practice.notification.dto.NotificationResponse;
import com.practice.notification.entity.Notification;
import com.practice.notification.event.OrderCreatedEvent;
import com.practice.notification.repository.NotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.Acknowledgment;
import org.springframework.stereotype.Service;


@Service
public class OrderEventConsumer {

    private static final Logger logger = LoggerFactory.getLogger(OrderEventConsumer.class);

    private final NotificationRepository repository;

    public OrderEventConsumer(NotificationRepository repository) {
        this.repository = repository;
    }


    @KafkaListener( topics = "order-events", groupId = "notification-group")
    public NotificationResponse consumeOrderCreatedEvent(OrderCreatedEvent orderCreatedEvent, Acknowledgment acknowledgment){

        logger.info("Inside the consumer method, orderId : {} , Event Type: {}",
                orderCreatedEvent.orderId(), orderCreatedEvent.eventType());

        Notification saved;

        try{
            saved = repository.save(new Notification(orderCreatedEvent.email(), "Your order " + orderCreatedEvent.orderId() + " has been created."));

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        logger.info("The result of order {} data is {}", orderCreatedEvent.orderId(), acknowledgment);

        return toResponse(saved);
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getRecipient(),
                notification.getMessage(), notification.getCreatedAt());
    }
}
