package com.f0bima.starter.product.application.dto;

import java.math.BigDecimal;

public record ProductCommand(String name, BigDecimal price) {
}
