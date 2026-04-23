package com.example.customerservice.controller;

import com.example.customerservice.dto.CustomerResponse;
import com.example.customerservice.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private static final Logger log = LoggerFactory.getLogger(CustomerController.class);
    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomer(
            @PathVariable String id,
            @RequestParam(defaultValue = "false") boolean slow,
            @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId) throws InterruptedException {

        if (slow) {
            Thread.sleep(2500);
        }

        log.info("Fetching customer id={}, correlationId={}", id, correlationId);
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }
}
