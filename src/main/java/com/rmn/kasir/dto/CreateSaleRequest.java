package com.rmn.kasir.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record CreateSaleRequest(
        @NotEmpty(message = "Daftar item wajib diisi")
        List<@NotNull(message = "Item tidak boleh kosong") @Valid SaleItemRequest> items,

        @NotNull(message = "Pembayaran wajib diisi")
        @DecimalMin(value = "0.00", message = "Pembayaran tidak boleh negatif")
        @Digits(integer = 13, fraction = 2, message = "Pembayaran maksimal 13 digit dan 2 angka desimal")
        BigDecimal paidAmount) {
}
