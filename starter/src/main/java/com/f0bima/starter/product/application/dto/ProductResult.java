package com.f0bima.starter.product.application.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResult(
        Long id,
        String name,
        BigDecimal price,
        LocalDateTime createdAt) {
}