package com.kartops.order.service;

import com.kartops.order.client.ProductClient;
import com.kartops.order.exception.InvalidQuantityException;
import com.kartops.order.model.Order;
import com.kartops.order.model.OrderRequest;
import com.kartops.order.model.ProductResponse;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class OrderService {

    private final ProductClient productClient;

    private final AtomicInteger orderIdGenerator = new AtomicInteger(1000);

    public OrderService(ProductClient productClient) {
        this.productClient = productClient;
    }

    public Order createOrder(OrderRequest request) {

        if (request.getQuantity() <= 0) {
            throw new InvalidQuantityException("Quantity must be greater than zero");
        }

        ProductResponse product = productClient.getProductById(request.getProductId());

        double totalPrice = product.getPrice() * request.getQuantity();

        int orderId = orderIdGenerator.incrementAndGet();

        return new Order(
                orderId,
                product.getId(),
                product.getName(),
                request.getQuantity(),
                product.getPrice(),
                totalPrice,
                "CREATED"
        );
    }
}