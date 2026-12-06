package com.kartops.order.exception;

public class ProductNotFoundException extends  RuntimeException{

    public ProductNotFoundException(String message) {
        super(message);
    }
}
