package com.example.orderservice.model;

public record Order(String orderId, String customerId, String product, int amount, String status) {
}
