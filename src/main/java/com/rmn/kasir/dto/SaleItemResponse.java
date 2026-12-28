package com.rmn.kasir.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.rmn.kasir.model.SaleItem;

public record SaleItemResponse(
        String productCode,
        String productName,
        BigDecimal unitPrice,
        int qty,
        BigDecimal subtotal) {

    public static SaleItemResponse from(SaleItem item) {
        return new SaleItemResponse(
                item.getProductCode(),
                item.getProductName(),
                item.getUnitPrice().setScale(2, RoundingMode.HALF_UP),
                item.getQty(),
                item.getSubtotal().setScale(2, RoundingMode.HALF_UP));
    }
}
