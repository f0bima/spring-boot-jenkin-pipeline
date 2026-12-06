package com.f0bima.starter.product.presentation.rest;

import com.f0bima.starter.product.application.dto.ProductCommand;
import com.f0bima.starter.product.application.dto.ProductResult;
import com.f0bima.starter.product.application.usecase.*;
import com.f0bima.starter.product.domain.exception.InvalidProductException;
import com.f0bima.starter.product.domain.exception.ProductNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ProductController.class, ProductExceptionHandler.class})
@Import(ProductRestMapper.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateProductUseCase createProductUseCase;

    @MockitoBean
    private ListProductsUseCase listProductsUseCase;

    @MockitoBean
    private GetProductByIdUseCase getProductByIdUseCase;

    @MockitoBean
    private UpdateProductUseCase updateProductUseCase;

    @MockitoBean
    private DeleteProductUseCase deleteProductUseCase;

    @Test
    @DisplayName("POST /api/products harus mengembalikan HTTP 201 Created")
    void shouldCreateProduct() throws Exception {
        ProductResult result = new ProductResult(
                1L, "Keyboard", new BigDecimal("500000.00"), LocalDateTime.of(2026, 12, 5, 9, 0)
        );
        when(createProductUseCase.execute(any(ProductCommand.class))).thenReturn(result);

        mockMvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Keyboard", "price": 500000.00}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Keyboard"));
    }

    @Test
    @DisplayName("GET /api/products harus mengembalikan HTTP 200 beserta list produk")
    void shouldListProducts() throws Exception {
        when(listProductsUseCase.execute()).thenReturn(List.of(
                new ProductResult(1L, "Keyboard", new BigDecimal("500000.00"), LocalDateTime.now())
        ));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Keyboard"));
    }

    @Test
    @DisplayName("GET /api/products/{id} harus mengembalikan HTTP 404 bila produk tidak ada")
    void shouldReturn404WhenNotFound() throws Exception {
        when(getProductByIdUseCase.execute(99L)).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /api/products/{id} harus mengembalikan HTTP 400 bila validasi domain gagal")
    void shouldReturn400WhenInvalid() throws Exception {
        when(updateProductUseCase.execute(eq(1L), any(ProductCommand.class)))
                .thenThrow(new InvalidProductException("Product price must be zero or positive"));

        mockMvc.perform(put("/api/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Keyboard", "price": -10}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("DELETE /api/products/{id} harus mengembalikan HTTP 204 No Content dan HTTP 404 jika tidak ada")
    void shouldDeleteProduct() throws Exception {
        mockMvc.perform(delete("/api/products/1"))
                .andExpect(status().isNoContent());

        doThrow(new ProductNotFoundException(99L)).when(deleteProductUseCase).execute(99L);
        mockMvc.perform(delete("/api/products/99"))
                .andExpect(status().isNotFound());
    }
}
