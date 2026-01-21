package com.example.order_service.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.Instant;
import java.time.LocalDateTime;

/**
 * DTO for order response.
 */
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrderResponse {
    /** Order ID */
    private Long id;
    /** User ID */
    private String userId;
    /** Order amount */
    private Double amount;
    /** Currency code */
    private String currency;
    /** Order status */
    private String status;
    /** Order creation timestamp */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
}
