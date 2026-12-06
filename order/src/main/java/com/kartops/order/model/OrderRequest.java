package com.kartops.order.model;

public class OrderRequest {

    private int productId;
    private int quantity;

    public OrderRequest(int productId, int quantity) {
        this.productId = productId;
        this.quantity = quantity;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getProductId() {
        return productId;
    }
}
