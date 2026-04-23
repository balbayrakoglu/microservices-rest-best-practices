# Microservices REST Best Practices Example

This is a small downloadable Spring Boot example with **two microservices**:

- `customer-service`
- `order-service`

It demonstrates these concepts in a simple way:

- REST communication between microservices
- DTO based API contract
- client abstraction (`CustomerClient`)
- timeout configuration
- retry
- circuit breaker
- standardized error response
- correlation ID propagation
- centralized exception handling
- basic idempotency for POST

## Flow

```text
Client -> order-service -> customer-service
```

When a client creates an order, `order-service` first calls `customer-service` to validate the customer.

## Project Structure

```text
microservices-rest-best-practices/
├── pom.xml
├── README.md
├── customer-service/
└── order-service/
```

## How to Run

Open two terminals.

### 1) Start customer-service

```bash
cd customer-service
mvn spring-boot:run
```

Runs on:

```text
http://localhost:8081
```

### 2) Start order-service

```bash
cd order-service
mvn spring-boot:run
```

Runs on:

```text
http://localhost:8080
```

## Available Endpoints

### customer-service

#### Get customer

```http
GET /api/v1/customers/{id}
```

Examples:

```bash
curl http://localhost:8081/api/v1/customers/1
curl http://localhost:8081/api/v1/customers/2
curl http://localhost:8081/api/v1/customers/999
```

#### Simulate slow downstream response

```bash
curl "http://localhost:8081/api/v1/customers/1?slow=true"
```

This is useful to trigger timeout/retry/circuit breaker from `order-service`.

### order-service

#### Create order

```http
POST /api/v1/orders
```

Example:

```bash
curl --location 'http://localhost:8080/api/v1/orders' \
--header 'Content-Type: application/json' \
--header 'X-Idempotency-Key: order-001' \
--header 'X-Correlation-Id: trace-123' \
--data '{
  "customerId": "1",
  "product": "Keyboard",
  "amount": 2
}'
```

## Test Scenarios

### 1) Happy path
Use customer `1` or `3`.

### 2) Inactive customer
Use customer `2`.

Expected: `409 CONFLICT`

### 3) Customer not found
Use customer `999`.

Expected: `503 SERVICE_UNAVAILABLE` from `order-service` because the downstream call is mapped into a domain-friendly error there.

### 4) Idempotency
Send the same request again with the same `X-Idempotency-Key`.

Expected: the existing order is returned instead of creating a new one.

### 5) Timeout / Retry / Circuit breaker
Make `customer-service` slow by manually calling with `slow=true`, or temporarily change the URI in `CustomerClientImpl` to include the slow parameter for experimentation.

The `order-service` is configured with:

- connect timeout: 1000 ms
- read timeout: 1000 ms
- retry: 3 attempts
- circuit breaker: opens after repeated failures

## Where to Look in the Code

### Abstraction
The important abstraction point is here:

- `order-service/src/main/java/com/example/orderservice/client/CustomerClient.java`
- `order-service/src/main/java/com/example/orderservice/client/CustomerClientImpl.java`

`OrderService` depends on the abstraction (`CustomerClient`), not on HTTP details directly.

### Correlation ID

- `CorrelationIdFilter` in both services
- `RestClientConfig` in `order-service` propagates `X-Correlation-Id`

### Standard Errors

- `GlobalExceptionHandler` in both services
- `ErrorResponse` in both services

### Resilience

- `CustomerClientImpl` uses `@Retry` and `@CircuitBreaker`
- `application.yml` contains resilience configuration

## Notes

This example uses in-memory repositories to keep the project small and focused on communication patterns.


## Run with Docker Compose

From the project root:

```bash
docker compose up --build
```

Services:

- order-service: http://localhost:8080
- customer-service: http://localhost:8081

Example requests:

```bash
curl http://localhost:8081/api/v1/customers/1
```

```bash
curl -X POST http://localhost:8080/api/v1/orders   -H "Content-Type: application/json"   -H "Idempotency-Key: order-123"   -d '{
    "customerId": "1",
    "product": "Keyboard",
    "amount": 2
  }'
```

Notes:

- In Docker Compose, `order-service` reaches `customer-service` by service name, not `localhost`.
- `CLIENTS_CUSTOMER_SERVICE_BASE_URL` overrides the local default from `application.yml`.
- Both images use multi-stage Docker builds so Maven stays in the build stage and the runtime image stays smaller.
