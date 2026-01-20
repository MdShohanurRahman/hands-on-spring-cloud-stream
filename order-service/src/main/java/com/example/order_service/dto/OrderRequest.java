package com.example.order_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

/**
 * DTO for order creation requests.
 */
@Setter
@Getter
public class OrderRequest {
    /** User ID placing the order */
    @NotNull
    private String userId;
    /** Order amount */
    @NotNull
    @Positive
    private Double amount;
    /** Currency code */
    @NotNull
    private String currency;
}
