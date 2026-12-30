package com.example.day34;

import java.math.BigDecimal;

public record ProductResponse(long id, String name, String sku, BigDecimal price, int quantity) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getSku(),
                product.getPrice(),
                product.getQuantity());
    }
}
