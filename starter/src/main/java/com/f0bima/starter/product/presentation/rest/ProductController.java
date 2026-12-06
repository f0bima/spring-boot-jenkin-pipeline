package com.f0bima.starter.product.presentation.rest;

import com.f0bima.starter.product.application.usecase.*;
import com.f0bima.starter.product.presentation.rest.dto.ProductRequest;
import com.f0bima.starter.product.presentation.rest.dto.ProductResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Product", description = "Endpoints CRUD manajemen produk")
public class ProductController {

    private final CreateProductUseCase createProductUseCase;
    private final ListProductsUseCase listProductsUseCase;
    private final GetProductByIdUseCase getProductByIdUseCase;
    private final UpdateProductUseCase updateProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final ProductRestMapper mapper;

    public ProductController(
            CreateProductUseCase createProductUseCase,
            ListProductsUseCase listProductsUseCase,
            GetProductByIdUseCase getProductByIdUseCase,
            UpdateProductUseCase updateProductUseCase,
            DeleteProductUseCase deleteProductUseCase,
            ProductRestMapper mapper) {
        this.createProductUseCase = createProductUseCase;
        this.listProductsUseCase = listProductsUseCase;
        this.getProductByIdUseCase = getProductByIdUseCase;
        this.updateProductUseCase = updateProductUseCase;
        this.deleteProductUseCase = deleteProductUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    @Operation(summary = "Tambah produk baru", description = "Menyimpan entitas produk baru ke dalam database")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Produk berhasil dibuat"),
            @ApiResponse(responseCode = "400", description = "Payload request tidak valid")
    })
    public ResponseEntity<ProductResponse> create(@RequestBody ProductRequest request) {
        ProductResponse response = mapper.toResponse(createProductUseCase.execute(mapper.toCommand(request)));
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "Daftar semua produk", description = "Mengambil semua daftar produk yang tersedia")
    @ApiResponse(responseCode = "200", description = "Daftar produk berhasil diambil")
    public ResponseEntity<List<ProductResponse>> findAll() {
        System.out.println("Executing findAll method in ProductController");
        List<ProductResponse> responses = listProductsUseCase.execute()
                .stream()
                .map(mapper::toResponse)
                .toList();
        // System.out.println("Mapped product responses: " + responses);
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detail produk berdasarkan ID", description = "Mengambil data detail produk berdasarkan ID produk")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk ditemukan"),
            @ApiResponse(responseCode = "404", description = "Produk dengan ID tersebut tidak ditemukan")
    })
    public ResponseEntity<ProductResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(mapper.toResponse(getProductByIdUseCase.execute(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Perbarui produk", description = "Memperbarui nama dan harga produk berdasarkan ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Produk berhasil diperbarui"),
            @ApiResponse(responseCode = "400", description = "Payload request tidak valid"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan")
    })
    public ResponseEntity<ProductResponse> update(@PathVariable Long id, @RequestBody ProductRequest request) {
        ProductResponse response = mapper.toResponse(updateProductUseCase.execute(id, mapper.toCommand(request)));
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Hapus produk", description = "Menghapus produk dari database berdasarkan ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Produk berhasil dihapus"),
            @ApiResponse(responseCode = "404", description = "Produk tidak ditemukan")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteProductUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
