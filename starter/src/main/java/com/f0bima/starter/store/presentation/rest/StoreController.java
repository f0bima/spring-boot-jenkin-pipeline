package com.f0bima.starter.store.presentation.rest;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.f0bima.starter.store.infrastructure.StoreJpaEntity;
import com.f0bima.starter.store.infrastructure.persistence.StoreService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/stores")
@Tag(name = "Store", description = "Endpoint CRUD manajemen store")
public class StoreController {

    private final StoreService service;

    public StoreController(StoreService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Daftar semua store", description = "Mengambil daftar store berdasarkan query parameter")
    public ResponseEntity<List<StoreJpaEntity>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

}
