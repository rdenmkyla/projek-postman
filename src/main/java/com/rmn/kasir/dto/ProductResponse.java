package com.rmn.kasir.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.rmn.kasir.model.Product;

public record ProductResponse(String code, String name, String category, BigDecimal price, int stock) {

    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getCode(),
                product.getName(),
                product.getCategory(),
                product.getPrice().setScale(2, RoundingMode.HALF_UP),
                product.getStock());
    }
}
