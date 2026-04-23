package com.example.orderservice.client;

import com.example.orderservice.dto.CustomerResponse;
import com.example.orderservice.exception.BadRequestException;
import com.example.orderservice.exception.DownstreamServiceException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class CustomerClientImpl implements CustomerClient {

    private static final Logger log = LoggerFactory.getLogger(CustomerClientImpl.class);
    private final RestClient customerRestClient;

    public CustomerClientImpl(RestClient customerRestClient) {
        this.customerRestClient = customerRestClient;
    }

    @Override
    @Retry(name = "customerService")
    @CircuitBreaker(name = "customerService", fallbackMethod = "fallbackCustomer")
    public CustomerResponse getCustomerById(String customerId) {
        try {
            return customerRestClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v1/customers/{id}").build(customerId))
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        if (response.getStatusCode().value() == 404) {
                            throw new DownstreamServiceException("Customer %s was not found in customer-service".formatted(customerId));
                        }
                        throw new BadRequestException("Client error while calling customer-service. status=%s".formatted(response.getStatusCode().value()));
                    })
                    .onStatus(HttpStatusCode::is5xxServerError,
                            (request, response) -> {
                                throw new DownstreamServiceException("customer-service returned 5xx status=%s".formatted(response.getStatusCode().value()));
                            })
                    .body(CustomerResponse.class);
        } catch (RestClientException ex) {
            log.error("Customer-service call failed for customerId={}", customerId, ex);
            throw new DownstreamServiceException("Failed to call customer-service: " + ex.getMessage());
        }
    }

    public CustomerResponse fallbackCustomer(String customerId, Throwable throwable) {
        throw new DownstreamServiceException("customer-service is temporarily unavailable for customerId=%s. reason=%s"
                .formatted(customerId, throwable.getMessage()));
    }
}
