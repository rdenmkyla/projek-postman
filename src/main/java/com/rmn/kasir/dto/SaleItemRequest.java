package com.rmn.kasir.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

// Satu item di dalam body transaksi.
public record SaleItemRequest(
        @NotBlank(message = "Kode produk wajib diisi")
        String productCode,

        @NotNull(message = "Qty wajib diisi")
        @Min(value = 1, message = "Qty minimal 1")
        Integer qty) {
}
