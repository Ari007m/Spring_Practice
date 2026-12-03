package com.practice.inventory.controller;

import com.practice.inventory.dto.*;
import com.practice.inventory.service.InventoryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@Validated
public class InventoryController {
    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse create(@Valid @RequestBody CreateProductRequest request) {
        return service.create(request);
    }

    @GetMapping("/products")
    public List<ProductResponse> findAll() {
        return service.findAll();
    }

    @PostMapping("/products/{productId}/reserve")
    public ReservationResponse reserve(
            @PathVariable Long productId,
            @RequestParam @Min(1) Integer quantity) {
        return service.reserve(productId, quantity);
    }
}
