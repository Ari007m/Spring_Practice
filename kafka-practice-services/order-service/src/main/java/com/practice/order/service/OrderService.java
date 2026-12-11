package com.practice.order.service;

import com.practice.order.dto.*;
import com.practice.order.entity.CustomerOrder;
import com.practice.order.event.OrderCreatedEvent;
import com.practice.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.time.Instant;
import java.util.List;

@Service
public class OrderService {
    private final OrderRepository repository;
    private final RestClient inventoryClient;
    private final RestClient notificationClient;
    private final OrderEventProducer orderEventProducer;

    public OrderService(OrderRepository repository,
                        @Qualifier("inventoryRestClient") RestClient inventoryClient,
                        @Qualifier("notificationRestClient") RestClient notificationClient,
                        OrderEventProducer orderEventProducer) {
        this.repository = repository;
        this.inventoryClient = inventoryClient;
        this.notificationClient = notificationClient;
        this.orderEventProducer = orderEventProducer;
    }

    public OrderResponse create(CreateOrderRequest request) {
        // Synchronous service-to-service REST call. You will later replace this flow with Kafka.
//        inventoryClient.post()
//                .uri("/api/inventory/products/{productId}/reserve?quantity={quantity}",
//                        request.productId(), request.quantity())
//                .retrieve()
//                .body(ReservationResponse.class);

        CustomerOrder saved = repository.save(new CustomerOrder(
                request.productId(), request.quantity(), request.customerEmail()));
fh
        // Another synchronous REST call, intentionally left for your Kafka implementation.
//        notificationClient.post()
//                .uri("/api/notifications")
//                .body(new NotificationRequest(request.customerEmail(),
//                        "Your order " + saved.getId() + " has been created."))
//                .retrieve()
//                .toBodilessEntity();

        orderEventProducer.publishOrderCreatedEvent(
                new OrderCreatedEvent(
                        saved.getId().toString(),
                        "ORDER_CREATED",
                        request.customerEmail(),
                        request.productId(),
                        request.quantity(),
                        Instant.now()
                )
        );
        return toResponse(saved);
    }

    public List<OrderResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    private OrderResponse toResponse(CustomerOrder order) {
        return new OrderResponse(order.getId(), order.getProductId(), order.getQuantity(),
                order.getCustomerEmail(), order.getStatus(), order.getCreatedAt());
    }
}
