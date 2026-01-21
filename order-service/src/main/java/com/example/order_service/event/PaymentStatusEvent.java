package com.example.order_service.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Event representing the result of a payment process (from payment-service).
 */
@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentStatusEvent {
    private Long orderId;
    private String status; // e.g. PAID, FAILED
    private String txnId;
    private String reason;
    private String processedAt;
}
