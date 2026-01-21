package com.example.payment_service.service;

import com.example.payment_service.event.OrderCreatedEvent;
import com.example.payment_service.event.PaymentStatusEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Service for processing payments.
 */
@Service
public class PaymentProcessor {
    /**
     * Processes a payment for the given order event.
     * @param order OrderCreatedEvent
     * @return PaymentStatusEvent with result
     */
    public PaymentStatusEvent processPayment(OrderCreatedEvent order) {
        // Simulate payment logic (success unless amount is negative for demo)
        boolean success = order.getAmount() != null && order.getAmount() > 0;
        PaymentStatusEvent result = new PaymentStatusEvent();
        result.setOrderId(order.getOrderId());
        result.setTxnId(UUID.randomUUID().toString());
        result.setProcessedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        result.setStatus(success ? "PAID" : "FAILED");
        result.setReason(success ? null : "Invalid amount");
        return result;
    }
}