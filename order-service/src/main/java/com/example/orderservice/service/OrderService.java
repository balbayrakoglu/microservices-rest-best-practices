package com.example.orderservice.service;

import com.example.orderservice.client.CustomerClient;
import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.CustomerResponse;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.CustomerInactiveException;
import com.example.orderservice.model.Order;
import com.example.orderservice.repository.InMemoryOrderRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class OrderService {

    private final CustomerClient customerClient;
    private final InMemoryOrderRepository repository;

    public OrderService(CustomerClient customerClient, InMemoryOrderRepository repository) {
        this.customerClient = customerClient;
        this.repository = repository;
    }

    public OrderResponse createOrder(CreateOrderRequest request, String idempotencyKey) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new BadRequestException("X-Idempotency-Key header is required");
        }

        return repository.findByIdempotencyKey(idempotencyKey)
                .map(existing -> new OrderResponse(
                        existing.orderId(),
                        existing.customerId(),
                        existing.product(),
                        existing.amount(),
                        existing.status()))
                .orElseGet(() -> createNewOrder(request, idempotencyKey));
    }

    private OrderResponse createNewOrder(CreateOrderRequest request, String idempotencyKey) {
        CustomerResponse customer = customerClient.getCustomerById(request.customerId());

        if (!customer.active()) {
            throw new CustomerInactiveException("Customer %s is inactive".formatted(request.customerId()));
        }

        Order order = new Order(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.customerId(),
                request.product(),
                request.amount(),
                "CREATED"
        );

        repository.save(order, idempotencyKey);

        return new OrderResponse(order.orderId(), order.customerId(), order.product(), order.amount(), order.status());
    }
}
