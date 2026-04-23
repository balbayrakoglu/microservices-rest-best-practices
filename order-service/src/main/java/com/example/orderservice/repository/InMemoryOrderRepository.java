package com.example.orderservice.repository;

import com.example.orderservice.model.Order;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryOrderRepository {

    private final Map<String, Order> orders = new ConcurrentHashMap<>();
    private final Map<String, String> idempotencyIndex = new ConcurrentHashMap<>();

    public Order save(Order order, String idempotencyKey) {
        orders.put(order.orderId(), order);
        idempotencyIndex.put(idempotencyKey, order.orderId());
        return order;
    }

    public Optional<Order> findByIdempotencyKey(String idempotencyKey) {
        return Optional.ofNullable(idempotencyIndex.get(idempotencyKey))
                .map(orders::get);
    }
}
