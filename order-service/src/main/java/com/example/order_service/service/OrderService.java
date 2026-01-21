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
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * Service for handling order creation and retrieval.
 * Handles persistence and outbox event creation for demo purposes.
 */
@Service
public class OrderService {
    private final OrderRepository orderRepo;
    private final OutboxEventRepository outboxRepo;
    private final ObjectMapper objectMapper;
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    /**
     * Constructor for dependency injection.
     * @param orderRepo Order repository
     * @param outboxRepo Outbox event repository
     */
    public OrderService(OrderRepository orderRepo, OutboxEventRepository outboxRepo) {
        this.orderRepo = orderRepo;
        this.outboxRepo = outboxRepo;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Creates a new order and persists an outbox event.
     * @param request Order request DTO
     * @return OrderResponse DTO
     */
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // Create and persist the order
        Order order = new Order();
        order.setUserId(request.getUserId());
        order.setAmount(request.getAmount());
        order.setCurrency(request.getCurrency());
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus("PENDING");
        order = orderRepo.save(order);

        // Create and persist the outbox event (as JSON)
        try {
            OrderCreatedEvent orderCreatedEvent = new OrderCreatedEvent();
            orderCreatedEvent.setOrderId(order.getId());
            orderCreatedEvent.setUserId(order.getUserId());
            orderCreatedEvent.setAmount(order.getAmount());
            orderCreatedEvent.setCurrency(order.getCurrency());
            orderCreatedEvent.setCreatedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            orderCreatedEvent.setStatus("PENDING");

            String eventJson = objectMapper.writeValueAsString(orderCreatedEvent);
            OutboxEvent event = new OutboxEvent();
            event.setEventType("OrderCreated");
            event.setPayload(eventJson);
            event.setCreatedAt(LocalDateTime.now());
            event.setSent(false);

            outboxRepo.save(event);
        } catch (JsonProcessingException ex) {
            logger.error("Failed to serialize OrderCreatedEvent for orderId {}", order.getId(), ex);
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

    /**
     * Retrieves an order by its ID.
     * @param id Order ID
     * @return Optional of Order
     */
    public Optional<Order> getOrderById(Long id) {
        return orderRepo.findById(id);
    }
}
