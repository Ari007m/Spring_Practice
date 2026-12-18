package com.example.order_service.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponseDTO {

    private Long orderId;
    private Long productId;
    private Integer quantity;
    private Double totalPrice;
    private String productName;
    private Double productPrice;
}


