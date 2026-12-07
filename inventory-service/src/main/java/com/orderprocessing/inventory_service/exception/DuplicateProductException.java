
package com.orderprocessing.inventory_service.exception;

public class DuplicateProductException extends RuntimeException {

    public DuplicateProductException(String sku) {
        super("Product already exists with SKU: " + sku);
    }
}
