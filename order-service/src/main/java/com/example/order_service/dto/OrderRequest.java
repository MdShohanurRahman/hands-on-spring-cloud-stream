package com.example.order_service.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class OrderRequest {
    public String userId;
    public Double amount;
    public String currency;
}
