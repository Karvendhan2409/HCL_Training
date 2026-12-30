package com.example.day34;

public final class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(long id) {
        super("Product not found: " + id);
    }
}
