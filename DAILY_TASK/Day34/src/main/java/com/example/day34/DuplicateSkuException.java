package com.example.day34;

public final class DuplicateSkuException extends RuntimeException {
    public DuplicateSkuException(String sku) {
        super("A product already exists with SKU: " + sku);
    }
}
