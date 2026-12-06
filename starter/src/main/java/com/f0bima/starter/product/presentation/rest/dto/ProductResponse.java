package com.f0bima.starter.product.presentation.rest.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductResponse(
        Long id,
        String name,
        BigDecimal price,
        LocalDateTime createdAt
) {
}
