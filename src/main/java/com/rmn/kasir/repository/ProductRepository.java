package com.rmn.kasir.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.rmn.kasir.model.Product;

import jakarta.persistence.LockModeType;

// Query database untuk tabel products.
// findByCodeForUpdate mengunci baris produk saat transaksi agar stok tidak bentrok.
public interface ProductRepository extends JpaRepository<Product, Long> {

    Optional<Product> findByCode(String code);

    boolean existsByCode(String code);

    List<Product> findAllByOrderByCodeAsc();

    List<Product> findByCodeContainingIgnoreCaseOrNameContainingIgnoreCaseOrderByCodeAsc(String code, String name);

    // Dipakai saat membuat transaksi supaya dua pembelian bersamaan tidak membuat stok minus.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.code = :code")
    Optional<Product> findByCodeForUpdate(@Param("code") String code);
}
