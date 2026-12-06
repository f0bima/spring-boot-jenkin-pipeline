package com.f0bima.starter.product.domain.entity;

import com.f0bima.starter.product.domain.exception.InvalidProductException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ProductTest {

    @Test
    @DisplayName("Product.create harus berhasil membuat entitas valid dengan createdAt terisi")
    void shouldCreateValidProduct() {
        Product product = Product.create("  Mechanical Keyboard  ", new BigDecimal("750000.00"));

        assertNull(product.getId());
        assertEquals("Mechanical Keyboard", product.getName());
        assertEquals(new BigDecimal("750000.00"), product.getPrice());
        assertNotNull(product.getCreatedAt());
    }

    @Test
    @DisplayName("Product.update harus memperbarui nama dan harga yang valid")
    void shouldUpdateProduct() {
        Product product = Product.create("Mouse", new BigDecimal("150000.00"));

        product.update("Gaming Mouse", new BigDecimal("250000.00"));

        assertEquals("Gaming Mouse", product.getName());
        assertEquals(new BigDecimal("250000.00"), product.getPrice());
    }

    @Test
    @DisplayName("Harus gagal jika nama kosong atau melebihi 100 karakter")
    void shouldRejectInvalidName() {
        assertThrows(InvalidProductException.class,
                () -> Product.create("   ", new BigDecimal("10000")));

        String longName = "a".repeat(101);
        assertThrows(InvalidProductException.class,
                () -> Product.create(longName, new BigDecimal("10000")));
    }

    @Test
    @DisplayName("Harus gagal jika harga null atau negatif")
    void shouldRejectInvalidPrice() {
        assertThrows(InvalidProductException.class,
                () -> Product.create("Monitor", null));

        assertThrows(InvalidProductException.class,
                () -> Product.create("Monitor", new BigDecimal("-1.00")));
    }
}
