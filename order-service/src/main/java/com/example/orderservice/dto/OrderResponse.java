package com.example.orderservice.dto;

public record OrderResponse(
        String orderId,
        String customerId,
        String product,
        int amount,
        String status
) {
}
