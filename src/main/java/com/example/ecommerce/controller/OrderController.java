package com.example.ecommerce.controller;

import com.example.ecommerce.model.Order;
import com.example.ecommerce.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders -> dat hang tu gio (khong can body)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Order checkout() {
        return orderService.checkout();
    }

    // GET /api/orders -> lich su don hang cua toi
    @GetMapping
    public List<Order> getMyOrders() {
        return orderService.getMyOrders();
    }

    // GET /api/orders/1 -> chi tiet 1 don (cua minh)
    @GetMapping("/{id}")
    public Order getById(@PathVariable Long id) {
        return orderService.getById(id);
    }
}
