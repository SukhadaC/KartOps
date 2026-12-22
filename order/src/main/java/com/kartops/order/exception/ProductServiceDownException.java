package com.kartops.order.exception;

public class ProductServiceDownException extends RuntimeException {
    public ProductServiceDownException(String message) {
        super(message);
    }
}
