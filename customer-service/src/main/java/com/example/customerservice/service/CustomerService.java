package com.example.customerservice.service;

import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.exception.CustomerNotFoundException;
import com.example.customerservice.repository.InMemoryCustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final InMemoryCustomerRepository repository;

    public CustomerService(InMemoryCustomerRepository repository) {
        this.repository = repository;
    }

    public CustomerResponse getCustomerById(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException("Customer %s not found".formatted(id)));
    }
}
