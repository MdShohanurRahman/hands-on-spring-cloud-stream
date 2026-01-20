package com.example.payment_service.event;

import java.time.Instant;

public class PaymentStatusEvent {
    public Long orderId;
    public String status; // e.g. PAID, FAILED
    public String txnId;
    public String reason;
    public Instant processedAt;
}