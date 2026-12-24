package com.kartops.order.controller;
//Extra line is added
import com.kartops.order.model.Order;
import com.kartops.order.model.OrderRequest;
import com.kartops.order.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/kartops/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping

    public String welcomeMessage()
    {
        return "Welcome to Orders";
    }


    @PostMapping
    public Order createOrder(@RequestBody OrderRequest request) {
        return orderService.createOrder(request);
    }
}