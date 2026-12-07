# Distributed Order Processing System

A backend-focused distributed order processing system built using Java, Spring Boot, Apache Kafka and PostgreSQL.

The system uses two independent microservices to manage order processing and inventory reservations through asynchronous event-driven communication.

## Architecture

**Order Service → Apache Kafka → Inventory Service**

**Inventory Service → Apache Kafka → Order Service**

### Microservices

**1. Order Service**
- Create and retrieve customer orders.
- Manage order lifecycle and status transitions.
- Publish order-created events to Kafka.
- Consume inventory reservation results.
- Persist order information using PostgreSQL.

**2. Inventory Service**
- Manage product inventory and available stock.
- Reserve, release and confirm inventory.
- Prevent duplicate reservations.
- Handle insufficient stock.
- Implement compensation when partial reservations fail.

## Technology Stack

- Java 21
- Spring Boot
- Spring Data JPA / Hibernate
- PostgreSQL
- Apache Kafka
- Maven
- JUnit 5 and Mockito
- Postman
- Docker

## Key Features

- Microservices architecture
- Asynchronous event-driven communication
- Independent database persistence
- Inventory reservation management
- Duplicate event handling and idempotent reservations
- Compensation logic for failed multi-item reservations
- Transaction management
- REST API development
- Unit testing and API testing

## Kafka Topics

| Topic | Purpose |
|---|---|
| `order.created.v1` | Order Service publishes newly created orders |
| `inventory.reservation-result.v1` | Inventory Service publishes reservation results |

## Local Development

### Prerequisites

- Java 21
- PostgreSQL
- Apache Kafka
- Maven

### Services

| Service | Default Port | Database |
|---|---:|---|
| Order Service | 8081 | order_db |
| Inventory Service | 8082 | inventory_db |

Configure database and Kafka connection details through environment variables.

### Run Order Service

```bash
cd order-service
./mvnw spring-boot:run
```

### Run Inventory Service

```bash
cd inventory-service
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd` instead of `./mvnw`.

Start PostgreSQL and Kafka before running the services.

## Testing

- Unit tests using JUnit 5 and Mockito.
- REST API testing using Postman.
- Kafka event processing and duplicate reservation scenarios.
- Inventory compensation and stock restoration scenarios.

## API Documentation

Postman collection: To be added.

## Deployment

Live deployment links: To be added.

## Author

**Veetarag Khot**

GitHub: https://github.com/VeetaragK
