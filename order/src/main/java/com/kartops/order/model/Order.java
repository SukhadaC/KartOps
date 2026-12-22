package com.kartops.order.model;

public class Order {


    private int orderId;
    private int productId;

    private String productName;
    private int quantity;
    private double unitPrice;
    private double totalPrice;
    private String status;

    public Order(int orderId, int productId, String productName, int quantity, double unitPrice, double totalPrice, String status) {
        this.orderId = orderId;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.status = status;
        this.totalPrice = totalPrice;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    public int getOrderId() {
        return orderId;
    }

    public int getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public String getStatus() {
        return status;
    }
}
