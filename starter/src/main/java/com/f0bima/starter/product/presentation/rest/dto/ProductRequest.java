package com.f0bima.starter.product.presentation.rest.dto;

import java.math.BigDecimal;

public record ProductRequest(String name, BigDecimal price) {
}
