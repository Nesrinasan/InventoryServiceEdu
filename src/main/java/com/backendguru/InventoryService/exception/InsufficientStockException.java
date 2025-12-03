package com.backendguru.InventoryService.exception;

public class InsufficientStockException extends RuntimeException {

    private final String productId;

    public InsufficientStockException(String message, String productId) {
        super(message);
        this.productId = productId;
    }

    public InsufficientStockException(String message) {
        this(message, null);
    }

    public String getProductId() {
        return productId;
    }
}