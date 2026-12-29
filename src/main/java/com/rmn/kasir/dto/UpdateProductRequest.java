package com.rmn.kasir.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Body untuk PUT /api/products/{code}; kode produk tidak ikut diubah.
public record UpdateProductRequest(
        @NotBlank(message = "Nama produk wajib diisi")
        @Size(max = 100, message = "Nama produk maksimal 100 karakter")
        String name,

        @NotBlank(message = "Kategori wajib diisi")
        @Size(max = 50, message = "Kategori maksimal 50 karakter")
        String category,

        @NotNull(message = "Harga wajib diisi")
        @DecimalMin(value = "0.01", message = "Harga harus lebih dari 0")
        @Digits(integer = 13, fraction = 2, message = "Harga maksimal 13 digit dan 2 angka desimal")
        BigDecimal price,

        @NotNull(message = "Stok wajib diisi")
        @Min(value = 0, message = "Stok tidak boleh negatif")
        Integer stock) {
}
