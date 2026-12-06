package com.f0bima.starter.product.application.usecase;

import com.f0bima.starter.product.application.dto.ProductCommand;
import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.domain.entity.Product;
import com.f0bima.starter.product.domain.exception.ProductNotFoundException;
import com.f0bima.starter.product.domain.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductUseCasesTest {

    @Mock
    private ProductRepository productRepository;

    private CreateProductUseCase createProductUseCase;
    private ListProductsUseCase listProductsUseCase;
    private GetProductByIdUseCase getProductByIdUseCase;
    private UpdateProductUseCase updateProductUseCase;
    private DeleteProductUseCase deleteProductUseCase;

    @BeforeEach
    void setUp() {
        createProductUseCase = new CreateProductUseCase(productRepository);
        listProductsUseCase = new ListProductsUseCase(productRepository);
        getProductByIdUseCase = new GetProductByIdUseCase(productRepository);
        updateProductUseCase = new UpdateProductUseCase(productRepository);
        deleteProductUseCase = new DeleteProductUseCase(productRepository);
    }

    @Test
    @DisplayName("CreateProductUseCase harus menyimpan produk dan mengembalikan ProductResult")
    void shouldCreateProduct() {
        LocalDateTime now = LocalDateTime.now();
        when(productRepository.save(any(Product.class)))
                .thenAnswer(inv -> {
                    Product arg = inv.getArgument(0);
                    return new Product(1L, arg.getName(), arg.getPrice(), now);
                });

        ProductResult result = createProductUseCase.execute(
                new ProductCommand("Laptop", new BigDecimal("15000000.00"))
        );

        assertEquals(1L, result.id());
        assertEquals("Laptop", result.name());
        assertEquals(new BigDecimal("15000000.00"), result.price());
        verify(productRepository).save(any(Product.class));
    }

    @Test
    @DisplayName("ListProductsUseCase harus mengembalikan daftar semua produk")
    void shouldFindAllProducts() {
        when(productRepository.findAll()).thenReturn(List.of(
                new Product(1L, "Item A", new BigDecimal("10000"), LocalDateTime.now()),
                new Product(2L, "Item B", new BigDecimal("20000"), LocalDateTime.now())
        ));

        List<ProductResult> results = listProductsUseCase.execute();

        assertEquals(2, results.size());
        assertEquals("Item A", results.getFirst().name());
    }

    @Test
    @DisplayName("GetProductByIdUseCase harus melempar ProductNotFoundException bila tidak ditemukan")
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> getProductByIdUseCase.execute(99L));
    }

    @Test
    @DisplayName("UpdateProductUseCase harus memperbarui produk yang ada")
    void shouldUpdateExistingProduct() {
        Product existing = new Product(1L, "Old Name", new BigDecimal("10000"), LocalDateTime.now());
        when(productRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(productRepository.save(any(Product.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductResult updated = updateProductUseCase.execute(
                1L, new ProductCommand("New Name", new BigDecimal("25000"))
        );

        assertEquals("New Name", updated.name());
        assertEquals(new BigDecimal("25000"), updated.price());
    }

    @Test
    @DisplayName("DeleteProductUseCase harus menghapus bila ada dan gagal bila tidak ditemukan")
    void shouldDeleteProductOrThrow() {
        when(productRepository.existsById(1L)).thenReturn(true);
        deleteProductUseCase.execute(1L);
        verify(productRepository).deleteById(1L);

        when(productRepository.existsById(404L)).thenReturn(false);
        assertThrows(ProductNotFoundException.class, () -> deleteProductUseCase.execute(404L));
    }
}
