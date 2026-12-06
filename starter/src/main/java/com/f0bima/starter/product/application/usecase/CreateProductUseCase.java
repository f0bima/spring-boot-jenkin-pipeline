package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.application.dto.ProductCommand;
import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.application.mapper.ProductMapper;
import com.f0bima.starter.product.domain.entity.Product;
import com.f0bima.starter.product.domain.repository.ProductRepository;

public class CreateProductUseCase {

    private final ProductRepository productRepository;

    public CreateProductUseCase(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductResult execute(ProductCommand command) {
        Product product = Product.create(command.name(), command.price());
        return ProductMapper.toResult(productRepository.save(product));
    }
}
