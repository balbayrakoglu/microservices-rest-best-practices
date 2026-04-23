package com.example.orderservice.client;

import com.example.orderservice.dto.CustomerResponse;

public interface CustomerClient {
    CustomerResponse getCustomerById(String customerId);
}
