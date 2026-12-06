package com.f0bima.starter.product.application.mapper;

import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.domain.entity.Product;

public final class ProductMapper {

    private ProductMapper() {
    }

    public static ProductResult toResult(Product product) {
        return new ProductResult(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCreatedAt()
        );
    }
}
