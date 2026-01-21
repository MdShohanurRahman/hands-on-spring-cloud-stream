package com.example.payment_service.event;

import lombok.*;

/**
 * Event representing an order creation.
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreatedEvent {
    private Long orderId;
    private String userId;
    private Double amount;
    private String currency;
    private String status;
    private String createdAt;
}