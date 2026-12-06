package com.f0bima.starter.product.domain.repository;

import com.f0bima.starter.product.domain.entity.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepository {
    Product save(Product product);
    List<Product> findAll();
    Optional<Product> findById(Long id);
    boolean existsById(Long id);
    void deleteById(Long id);
}
