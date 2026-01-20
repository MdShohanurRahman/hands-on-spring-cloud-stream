package com.example.order_service.event;

import java.time.Instant;

public class OrderCreatedEvent {
    public Long orderId;
    public String userId;
    public Double amount;
    public String currency;
    public Instant createdAt;
}