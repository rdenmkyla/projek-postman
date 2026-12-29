package com.rmn.kasir.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rmn.kasir.model.Sale;

// Query tabel sales: detail struk, riwayat, dan laporan harian.
public interface SaleRepository extends JpaRepository<Sale, Long> {

    Optional<Sale> findByReceiptNumber(String receiptNumber);

    List<Sale> findAllByOrderByCreatedAtDescIdDesc();

    List<Sale> findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtDescIdDesc(
            LocalDateTime from, LocalDateTime to);

    List<Sale> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            LocalDateTime from, LocalDateTime to);
}
