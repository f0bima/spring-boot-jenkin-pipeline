package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.domain.exception.ProductNotFoundException;
import com.f0bima.starter.product.domain.repository.ProductRepository;

public class DeleteProductUseCase {

    private final ProductRepository productRepository;

    public DeleteProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public void execute(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }
}
