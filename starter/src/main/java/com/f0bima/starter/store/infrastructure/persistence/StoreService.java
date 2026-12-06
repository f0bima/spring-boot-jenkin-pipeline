package com.f0bima.starter.store.infrastructure.persistence;

import java.util.List;

import org.springframework.stereotype.Service;

import com.f0bima.starter.store.infrastructure.SpringDataStoreRepository;
import com.f0bima.starter.store.infrastructure.StoreJpaEntity;

@Service
public class StoreService {
    private final SpringDataStoreRepository repository;

    public StoreService(SpringDataStoreRepository repository) {
        this.repository = repository;
    }

    public List<StoreJpaEntity> findAll() {
        return repository.findAll();
    }
}
