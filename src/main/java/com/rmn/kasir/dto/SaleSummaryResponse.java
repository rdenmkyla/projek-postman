package com.rmn.kasir.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

// Bentuk respons ringkasan penjualan harian.
public record SaleSummaryResponse(
        LocalDate date,
        long totalTransactions,
        long totalItemsSold,
        BigDecimal totalRevenue) {
}
