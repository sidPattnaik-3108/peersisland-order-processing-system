# Order Processing System

## Overview

Order Processing System is a Spring Boot 3.x backend application built using Java 21 that provides APIs for managing e-commerce orders.

The application follows an API-First approach using OpenAPI specifications and supports:

* Order Creation
* Order Retrieval
* Order Listing
* Order Status Updates
* Order Cancellation
* Automated Status Processing via Scheduler

---

## Features

### Create Order

Customers can create orders containing multiple items.

Initial order status:

```text
PENDING
```

---

### Retrieve Order

Retrieve complete order information using Order ID.

Includes:

* Customer Details
* Order Items
* Order Status
* Total Amount
* Audit Information

---

### List Orders

Retrieve all orders.

Supports:

* Status filtering
* Pagination

Example:

```http
GET /api/v1/orders?status=PENDING&page=0&size=20
```

---

### Update Order Status

Supported statuses:

```text
PENDING
PROCESSING
SHIPPED
DELIVERED
CANCELLED
```

Valid transitions:

```text
PENDING    -> PROCESSING
PROCESSING -> SHIPPED
SHIPPED    -> DELIVERED
PENDING    -> CANCELLED
```

Invalid transitions are rejected with business exceptions.

---

### Cancel Order

Orders may only be cancelled while in:

```text
PENDING
```

state.

---

### Automated Processing

A scheduled job runs every 5 minutes and automatically transitions:

```text
PENDING -> PROCESSING
```

orders.

---

# Technology Stack

| Technology      | Version   |
| --------------- | --------- |
| Java            | 21        |
| Spring Boot     | 3.2.3     |
| Spring Data JPA | Latest    |
| OpenAPI         | 3.0       |
| Swagger UI      | SpringDoc |
| H2 Database     | Runtime   |
| Lombok          | Latest    |
| MapStruct       | 1.5.5     |
| Maven           | Latest    |
| Actuator        | Enabled   |

---

# Architecture

The application follows a layered architecture.

```text
Client
   |
   v
Controller Layer
   |
   v
Service Layer
   |
   v
Repository Layer
   |
   v
H2 Database
```

Project Structure:

```text
com.company.orderprocessing
│
├── controller
├── entity
├── exception
├── mapper
├── repository
├── scheduler
├── service
│   └── impl
├── openapi
└── OrderProcessingApplication
```

---

# Database Design

## Order

| Column         | Type      |
| -------------- | --------- |
| id             | UUID      |
| customer_name  | VARCHAR   |
| customer_email | VARCHAR   |
| status         | ENUM      |
| total_amount   | DECIMAL   |
| created_at     | TIMESTAMP |
| updated_at     | TIMESTAMP |

---

## Order Item

| Column       | Type    |
| ------------ | ------- |
| id           | UUID    |
| product_id   | VARCHAR |
| product_name | VARCHAR |
| quantity     | INTEGER |
| unit_price   | DECIMAL |
| line_total   | DECIMAL |
| order_id     | UUID    |

---

## Relationship

```text
Order (1)
   |
   |----< OrderItem (N)
```

---

# API Endpoints

Base Path:

```text
/api/v1/orders
```

---

## Create Order

```http
POST /api/v1/orders
```

---

## Get Order

```http
GET /api/v1/orders/{id}
```

---

## List Orders

```http
GET /api/v1/orders
```

Query Parameters:

```text
status
page
size
```

---

## Update Status

```http
PATCH /api/v1/orders/{id}/status
```

---

## Cancel Order

```http
DELETE /api/v1/orders/{id}
```

---

# Running the Application

## Prerequisites

* Java 21
* Maven 3.9+

---

## Build

```bash
mvn clean compile
```

---

## Run

```bash
mvn spring-boot:run
```

## Test

```bash
mvn test
```

Application starts on:

```text
http://localhost:8081
```

---

# Swagger UI

Available at:

```text
http://localhost:8081/swagger-ui.html
```

or

```text
http://localhost:8081/swagger-ui/index.html
```

---

# OpenAPI Specification

Location:

```text
src/main/resources/openapi/openapi.yaml
```

The project uses OpenAPI Generator Maven Plugin to generate API contracts.

---

# H2 Database Console

URL:

```text
http://localhost:8081/h2-console
```

Configuration:

```text
JDBC URL:
jdbc:h2:mem:orderdb

Username:
sa

Password:
password
```

---

# Scheduler

Configuration:

```yaml
order:
  scheduler:
    fixed-rate: 300000
```

Default:

```text
300000 ms = 5 minutes
```

Responsibilities:

* Fetch PENDING orders
* Convert to PROCESSING
* Log processing results

---

# Logging

Configured using Logback.

Features:

* Structured logging
* Correlation ID support
* Scheduler tracing
* Service-level logging

Pattern:

```text
[traceId=<correlationId>]
```

---

# Monitoring

Spring Boot Actuator endpoints enabled.

Available Endpoints:

```text
/actuator/health
/actuator/info
/actuator/metrics
```

---

# Exception Handling

Global exception handling is implemented.

Custom Exceptions:

```text
OrderNotFoundException

InvalidOrderStateException
```

Handled centrally using:

```text
GlobalExceptionHandler
```

---

# Sample Create Order Request

```json
{
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "items": [
    {
      "productId": "P1001",
      "productName": "Laptop",
      "quantity": 1,
      "unitPrice": 50000
    }
  ]
}
```

---

# Sample Response

```json
{
  "id": "8f4f4a76-6c2c-4d0d-a24a-7d5b5f5c97e1",
  "customerName": "John Doe",
  "customerEmail": "john@example.com",
  "status": "PENDING",
  "totalAmount": 50000
}
```

---

# Assumptions

* Orders are stored in-memory using H2.
* No authentication/authorization is implemented.
* Inventory validation is out of scope.
* Payment processing is out of scope.
* Notifications are out of scope.

---

# Author

Order Processing System

Siddhant Pattnaik | Java 21 | Spring Boot 3.x | API First Design
