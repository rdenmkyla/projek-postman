package com.rmn.kasir.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.rmn.kasir.model.Sale;

// Bentuk respons struk digital untuk transaksi.
public record SaleResponse(
        String receiptNumber,

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime createdAt,

        String cashier,
        List<SaleItemResponse> items,
        BigDecimal total,
        BigDecimal paidAmount,
        BigDecimal change) {

    public static SaleResponse from(Sale sale) {
        return new SaleResponse(
                sale.getReceiptNumber(),
                sale.getCreatedAt(),
                sale.getCashierUsername(),
                sale.getItems().stream().map(SaleItemResponse::from).toList(),
                sale.getTotal().setScale(2, RoundingMode.HALF_UP),
                sale.getPaidAmount().setScale(2, RoundingMode.HALF_UP),
                sale.getChangeAmount().setScale(2, RoundingMode.HALF_UP));
    }
}
