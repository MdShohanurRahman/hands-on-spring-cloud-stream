package com.example.order_service.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    public Long id;
    public String userId;
    public Double amount;
    public String currency;
    public String status;
    public Instant createdAt;
}
