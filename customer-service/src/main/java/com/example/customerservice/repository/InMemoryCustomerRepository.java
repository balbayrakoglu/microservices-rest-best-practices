package com.example.customerservice.repository;

import com.example.customerservice.dto.CustomerResponse;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryCustomerRepository {

    private final Map<String, CustomerResponse> customers = new ConcurrentHashMap<>();

    @PostConstruct
    void init() {
        customers.put("1", new CustomerResponse("1", "Burak", true));
        customers.put("2", new CustomerResponse("2", "Ayse", false));
        customers.put("3", new CustomerResponse("3", "Ali", true));
    }

    public Optional<CustomerResponse> findById(String id) {
        return Optional.ofNullable(customers.get(id));
    }
}
