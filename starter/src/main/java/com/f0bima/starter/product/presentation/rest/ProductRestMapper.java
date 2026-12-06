package com.f0bima.starter.product.presentation.rest;

import com.f0bima.starter.product.application.dto.ProductCommand;
import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.presentation.rest.dto.ProductRequest;
import com.f0bima.starter.product.presentation.rest.dto.ProductResponse;
import org.springframework.stereotype.Component;

@Component
public class ProductRestMapper {

    public ProductCommand toCommand(ProductRequest request) {
        return new ProductCommand(request.name(), request.price());
    }

    public ProductResponse toResponse(ProductResult result) {
        return new ProductResponse(
                result.id(),
                result.name(),
                result.price(),
                result.createdAt()
        );
    }
}
