package com.example.order_service.controller;

import com.example.order_service.dto.OrderResponseDTO;
import com.example.order_service.dto.ProductDTO;
import com.example.order_service.entity.Order;
import com.example.order_service.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderRepository orderRepository;
    private final WebClient.Builder webClientBuilder;

    @PostMapping("/place-order")
//    @CircuitBreaker(name = "order_service", fallbackMethod = "fallbackMethod")
//    @Retry(name = "order_service")
    @RateLimiter(name = "order_service")
    public Mono<ResponseEntity<OrderResponseDTO>> placeOrder(@RequestBody Order order) {
        return webClientBuilder.build()
                .get()
                .uri("http://localhost:8081/products/" + order.getProductId())
                .retrieve()
                .bodyToMono(ProductDTO.class)
                .map(productDTO -> {
                    OrderResponseDTO responseDTO = new OrderResponseDTO();
                    responseDTO.setProductId(order.getProductId());
                    responseDTO.setQuantity(order.getQuantity());
                    responseDTO.setProductName(productDTO.getName());
                    responseDTO.setProductPrice(productDTO.getPrice());
                    responseDTO.setTotalPrice(order.getQuantity() * productDTO.getPrice());

                    Order savedOrder = orderRepository.save(order);
                    responseDTO.setOrderId(savedOrder.getId());
                    return ResponseEntity.ok(responseDTO);
                });
    }

    @GetMapping
    public List getAllOrders() {
        return orderRepository.findAll();
    }

    public String fallbackMethod(Exception e){
        return "fallback method from order service";
    }
}