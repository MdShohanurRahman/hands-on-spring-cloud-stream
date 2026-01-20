package com.example.payment_service.service;

import com.example.payment_service.event.OrderCreatedEvent;
import com.example.payment_service.event.PaymentStatusEvent;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentProcessor {
    public PaymentStatusEvent processPayment(OrderCreatedEvent order) {
        // Simulate payment logic (success unless amount is negative for demo)
        boolean success = order.amount != null && order.amount > 0;
        PaymentStatusEvent result = new PaymentStatusEvent();
        result.orderId = order.orderId;
        result.txnId = UUID.randomUUID().toString();
        result.processedAt = Instant.now();
        result.status = success ? "PAID" : "FAILED";
        result.reason = success ? null : "Invalid amount";
        return result;
    }
}