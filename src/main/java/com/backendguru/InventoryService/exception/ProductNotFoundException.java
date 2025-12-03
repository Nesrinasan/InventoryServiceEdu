package com.backendguru.InventoryService.exception;

public class ProductNotFoundException extends RuntimeException {

    private final String productId;

    public ProductNotFoundException(String message, String productId) {
        super(message);
        this.productId = productId;
    }

    public ProductNotFoundException(String message) {
        this(message, null);
    }

    public String getProductId() {
        return productId;
    }
}