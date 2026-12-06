package com.f0bima.starter.product.infrastructure.persistence;

import com.f0bima.starter.product.domain.entity.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductPersistenceMapper {

    ProductJpaEntity toJpaEntity(Product product) {
        return new ProductJpaEntity(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getCreatedAt()
        );
    }

    Product toDomain(ProductJpaEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getPrice(),
                entity.getCreatedAt()
        );
    }
}
