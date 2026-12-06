package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.application.mapper.ProductMapper;
import com.f0bima.starter.product.domain.repository.ProductRepository;

import java.util.List;

public class ListProductsUseCase {

    private final ProductRepository productRepository;

    public ListProductsUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<ProductResult> execute() {
        return productRepository.findAll()
                .stream()
                .map(ProductMapper::toResult)
                .toList();
    }
}
