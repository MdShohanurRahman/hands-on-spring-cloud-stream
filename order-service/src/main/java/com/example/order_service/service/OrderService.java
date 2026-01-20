package com.example.order_service.service;

import com.example.order_service.entity.Order;
import com.example.order_service.entity.OutboxEvent;
import com.example.order_service.event.OrderCreatedEvent;
import com.example.order_service.repository.OrderRepository;
import com.example.order_service.repository.OutboxEventRepository;
import com.example.order_service.dto.OrderRequest;
import com.example.order_service.dto.OrderResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    public OrderService(OrderRepository orderRepo, OutboxEventRepository outboxRepo) {
        this.orderRepo = orderRepo;
        this.outboxRepo = outboxRepo;
    }

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // 1. Create and persist the order
        Order order = new Order();
        order.setUserId(request.userId);
        order.setAmount(request.amount);
        order.setCurrency(request.currency);
        order.setCreatedAt(Instant.now());
        order.setStatus("PENDING");
        order = orderRepo.save(order);

        // 2. Create and persist the outbox event (as JSON)
        try {
            String eventJson = objectMapper.writeValueAsString(request);
            OutboxEvent event = new OutboxEvent();
            event.setEventType("OrderCreated");
            event.setPayload(eventJson);
            event.setCreatedAt(Instant.now());
            event.setSent(false);
            outboxRepo.save(event);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to serialize OrderCreatedEvent", ex);
        }
        logger.info("Created order with ID: {}", order.getId());
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .amount(order.getAmount())
                .currency(order.getCurrency())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepo.findById(id);
    }
}
