package com.practice.inventory.service;

import com.practice.inventory.dto.*;
import com.practice.inventory.entity.Product;
import com.practice.inventory.exception.*;
import com.practice.inventory.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class InventoryService {
    private final ProductRepository repository;

    public InventoryService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse create(CreateProductRequest request) {
        Product saved = repository.save(new Product(request.name(), request.availableQuantity()));
        return toResponse(saved);
    }

    public List<ProductResponse> findAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public ReservationResponse reserve(Long productId, Integer quantity) {
        Product product = repository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException(productId));

        if (product.getAvailableQuantity() < quantity) {
            throw new InsufficientStockException("Insufficient stock for product " + productId);
        }

        product.setAvailableQuantity(product.getAvailableQuantity() - quantity);
        return new ReservationResponse(productId, quantity, product.getAvailableQuantity(), "RESERVED");
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getAvailableQuantity());
    }
}
