package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.application.dto.ProductCommand;
import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.application.mapper.ProductMapper;
import com.f0bima.starter.product.domain.entity.Product;
import com.f0bima.starter.product.domain.exception.ProductNotFoundException;
import com.f0bima.starter.product.domain.repository.ProductRepository;

public class UpdateProductUseCase {

    private final ProductRepository productRepository;

    public UpdateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResult execute(Long id, ProductCommand command) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        product.update(command.name(), command.price());
        return ProductMapper.toResult(productRepository.save(product));
    }
}
