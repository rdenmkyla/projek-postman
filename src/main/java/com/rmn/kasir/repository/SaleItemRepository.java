package com.rmn.kasir.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rmn.kasir.model.SaleItem;

// Query tabel sale_items, dipakai untuk mengecek produk yang sudah pernah terjual.
public interface SaleItemRepository extends JpaRepository<SaleItem, Long> {

    boolean existsByProduct_Id(Long productId);
}
