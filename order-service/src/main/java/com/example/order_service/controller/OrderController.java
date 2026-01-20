package com.example.order_service.controller;

import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import com.example.order_service.entity.Order;
import com.example.order_service.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/orders")
@Validated
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Create an order (POST /orders)
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(@RequestBody @jakarta.validation.Valid OrderRequest request) {
        OrderResponse response = orderService.createOrder(request);
        // Return 201 Created for resource creation
        return ResponseEntity.status(201).body(response);
    }

    /**
     * Get an order by ID (GET /orders/{id})
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(@PathVariable Long id) {
        Optional<Order> maybeOrder = orderService.getOrderById(id);
        return maybeOrder.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}