package com.example.demo.dto;

import java.util.List;

public record UserWithOrdersCache(
        Long id,
        String name,
        List<String> products
) {}
