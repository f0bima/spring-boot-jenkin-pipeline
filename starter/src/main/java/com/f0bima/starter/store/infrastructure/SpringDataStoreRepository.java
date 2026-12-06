package com.f0bima.starter.store.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * SpringDataStoreRepository
 */
public interface SpringDataStoreRepository extends JpaRepository<StoreJpaEntity, Long> {

}