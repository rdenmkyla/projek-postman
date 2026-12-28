package com.rmn.kasir.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rmn.kasir.model.SaleItem;

public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    boolean existsByProduct_Id(Long productId);
}
