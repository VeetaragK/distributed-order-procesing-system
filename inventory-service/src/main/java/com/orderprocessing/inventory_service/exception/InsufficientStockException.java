
package com.orderprocessing.inventory_service.exception;

public class InsufficientStockException extends RuntimeException {

    public InsufficientStockException(String sku) {
        super("Insufficient stock for product: " + sku);
    }
}
