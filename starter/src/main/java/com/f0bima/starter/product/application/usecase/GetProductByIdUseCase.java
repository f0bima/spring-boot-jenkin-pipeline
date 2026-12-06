package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.application.mapper.ProductMapper;
import com.f0bima.starter.product.domain.entity.Product;
import com.f0bima.starter.product.domain.exception.ProductNotFoundException;
import com.f0bima.starter.product.domain.repository.ProductRepository;

public class GetProductByIdUseCase {

    private final ProductRepository productRepository;

    public GetProductByIdUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResult execute(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return ProductMapper.toResult(product);
    }
}
