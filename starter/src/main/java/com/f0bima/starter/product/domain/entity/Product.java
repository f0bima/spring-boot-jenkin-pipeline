package com.f0bima.starter.product.domain.entity;

import com.f0bima.starter.product.domain.exception.InvalidProductException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

public class Product {

    private static final int MAX_NAME_LENGTH = 100;

    private final Long id;
    private String name;
    private BigDecimal price;
    private final LocalDateTime createdAt;

    public Product(Long id, String name, BigDecimal price, LocalDateTime createdAt) {
        validate(name, price);
        this.id = id;
        this.name = name.trim();
        this.price = price;
        this.createdAt = Objects.requireNonNull(createdAt, "Product createdAt must not be null");
    }

    public static Product create(String name, BigDecimal price) {
        return new Product(null, name, price, LocalDateTime.now());
    }

    public void update(String name, BigDecimal price) {
        validate(name, price);
        this.name = name.trim();
        this.price = price;
    }

    private static void validate(String name, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new InvalidProductException("Product name must not be blank");
        }
        if (name.trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidProductException("Product name must not exceed " + MAX_NAME_LENGTH + " characters");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidProductException("Product price must be zero or positive");
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
