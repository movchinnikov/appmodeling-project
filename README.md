# Online Shopping Microservices System

A professional microservices-based online shopping system built with Spring Boot, Eureka, RabbitMQ, and PostgreSQL.

## Architecture

The system consists of several microservices interacting both synchronously (REST) and asynchronously (RabbitMQ):
- **Eureka Server**: Service discovery and load balancing.
- **WebUser Service**: Manages user authentication and states (NEW, ACTIVE, etc.).
- **Customer Service**: Focuses on customer profiles and accounts. Initializes profile automatically via RabbitMQ.
- **Shopping Service**: Handles product browsing and cart management.
- **Order & Payment Service**: Processes orders and payments using the Outbox pattern.

## Tech Stack
- **Spring Boot 3.x** / Java 17
- **Spring Cloud Netflix Eureka**
- **RabbitMQ** (Message Broker)
- **PostgreSQL** (Multiple databases on one instance)
- **Thymeleaf** (Premium UI)
- **Vavr** (Functional logic)
- **Lombok** (Boilerplate reduction)
- **Springdoc OpenAPI** (Swagger)

## Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 17 (for local building)
- Maven (optional, included in `run.sh`)

### Running the System
1. **Grant execution permission to the run script:**
   ```bash
   chmod +x run.sh
   ```
2. **Build and start all services:**
   ```bash
   ./run.sh
   ```

### Access Points
- **Unified Frontend**: [http://localhost:8080](http://localhost:8080) (Recommended)
- **Eureka Dashboard**: [http://localhost:8761](http://localhost:8761)
- **Individual Service Hubs** (Internal ports):
    - WebUser: [http://localhost:8081/users](http://localhost:8081/users)
    - Customer: [http://localhost:8082/customers](http://localhost:8082/customers)
    - Shopping: [http://localhost:8083/shopping/products](http://localhost:8083/shopping/products)
    - Orders: [http://localhost:8084/orders](http://localhost:8084/orders)
- **RabbitMQ Dashboard**: [http://localhost:15672](http://localhost:15672) (guest/guest)

## API Testing
The system includes Swagger UI for each service:
- [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html)
- [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html)
- [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html)

A **Postman Collection** is provided in: `shopping-api.postman_collection.json`.

## Patterns Used
- **Repository Pattern**: Using `EntityManager.persist()` for data access.
- **Unit of Work**: Atomic transactions across multiple repositories.
- **Outbox Pattern**: Reliable event delivery for eventual consistency.
