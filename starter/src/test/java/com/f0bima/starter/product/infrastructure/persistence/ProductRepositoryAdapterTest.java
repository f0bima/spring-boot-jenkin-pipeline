package com.f0bima.starter.product.infrastructure.persistence;

import com.f0bima.starter.product.domain.entity.Product;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@Import({ProductRepositoryAdapter.class, ProductPersistenceMapper.class})
class ProductRepositoryAdapterTest {

    @Autowired
    private ProductRepositoryAdapter repositoryAdapter;

    @Test
    @DisplayName("Adapter harus menyimpan, mengambil, dan menghapus Product domain via JPA")
    void shouldPersistAndLoadDomainProduct() {
        Product saved = repositoryAdapter.save(Product.create("Monitor 27 inch", new BigDecimal("3200000.00")));

        assertNotNull(saved.getId());
        assertEquals("Monitor 27 inch", saved.getName());

        Optional<Product> loaded = repositoryAdapter.findById(saved.getId());
        assertTrue(loaded.isPresent());
        assertEquals(0, new BigDecimal("3200000.00").compareTo(loaded.get().getPrice()));

        assertTrue(repositoryAdapter.existsById(saved.getId()));
        repositoryAdapter.deleteById(saved.getId());
        assertFalse(repositoryAdapter.existsById(saved.getId()));
    }
}
