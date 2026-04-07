---
marp: true
theme: uncover
class: invert
paginate: true
style: |
  section {
    font-size: 28px;
  }
  h1 {
    font-size: 1.5em;
  }
  h2 {
    font-size: 1.25em;
  }
  li, p {
    font-size: 28px;
    line-height: 1.4;
  }
  section.lead {
    background-color: #2c3e50;
    color: white;
  }
  section.content {
    background-color: #ecf0f1;
    color: #2c3e50;
    text-align: left;
  }
  section.content h1, section.content h2 {
    color: #e74c3c;
  }
  img {
    background-color: white;
    border-radius: 8px;
    padding: 10px;
    max-height: 480px;
    max-width: 95%;
    margin: 0 auto;
    display: block;
    object-fit: contain;
  }
---

<!-- class: lead -->

# Online Shopping Microservices System
## Advanced Java Project Presentation
**Group 3**
Maksim Ovchinnikov & Shirishkumar Patel

---

<!-- class: content -->

# 1. Project Overview

*An enterprise-grade Online Shopping Microservices ecosystem.*

- **Problem:** Monolithic shopping applications are hard to scale, difficult to maintain, and prone to single points of failure.
- **Solution:** A highly available, event-driven microservice architecture with separated data boundaries and resilient messaging.
- **Target Users:** Customers placing online orders, tracking deliveries, and managing standard user accounts.
- **Core Features:** User Registration & Profile generation, Product Catalog, Cart Checkout, Eventual Consistency Event Publishing, centralized Gateway Routing.

---

<!-- class: content -->

# 2. Technology Framework Implemented
*The core technologies driving our system:*

- **Frontend / Client interaction:** RESTful HTTP requests via Postman and Web clients.
- **Backend Service Layer:** Java 17, Spring Boot, Spring Cloud (Netflix Eureka, Gateway).
- **Data & Persistence Layer:** Spring Data JPA, Hibernate, PostgreSQL.
- **API Communication & Async Messaging:** REST API (JSON payloads), RabbitMQ (Message Broker).
- **Deployment & Architecture:** Docker Compositing for orchestrating 7+ interrelated containers and services.

---

<!-- class: content -->

# 3. System Architecture

![Architecture Component Diagram](component.png)

---

<!-- class: content -->

# 4. Core Microservices

- **Gateway-Service (Port 8080):** Centralized routing for clients. Connects the outside world safely to internal clusters.
- **WebUser-Service:** Handles User authentication and accounts. Publishes Registration async events.
- **Customer-Service:** Manages User customer profiles securely. Integrates asynchronously with WebUser via RabbitMQ.
- **Shopping-Service:** Core domain handling products and shopping cart.
- **Order-Payment-Service:** Manages checkout orchestrations and outbox events synchronization.

---

<!-- class: content -->

# 5. Outbox Event Pattern in Action

![Order Placement Sequence](sequence_order.png)

---

<!-- class: content -->

# 6. Why We Chose This Framework

- **RESTful Endpoints over HTTP:** Standardized API contracts simplify UI development and integration testing via Postman payloads.
- **Message Broker (RabbitMQ):** Enabled decoupled, asynchronous messaging allowing `Shopping` inventory updates without locking the `Checkout` API response.
- **Spring Boot & Netflix Eureka:** Huge reduction in boilerplate configurations. Eureka enabled dynamic scaling and routing without hardcoded IP allocations.
- **Transactional Outbox Pattern:** Ensures high consistency. Events are written to the database in the same transaction as state changes, eliminating dual-write problems.

---

<!-- class: content -->

# 7. Key Challenges Faced

- **Managing Distributed Transactions:** Ensuring an Order is not placed if an Inventory drops asynchronously. Dealing with inter-service data consistency.
- **Service Dependencies and Boot Sequencing:** In Docker, configuring wait states to ensure Eureka and PostgreSQL are ready before application containers connect.
- **Outbox Pattern Nuances:** RabbitMQ retry-loops and ensuring `@Transactional` boundaries do not negatively affect application memory on scheduled task executions.
- **Gateway Cross Origin (CORS):** Validating authentication headers across separated microservices reliably.

---

<!-- class: content -->

# 8. Solutions & Lessons Learned

- **Decoupled Architecture Works:** Moving from synchronous REST updates between `Order` and `Shopping` to async RabbitMQ events significantly improved API response times.
- **Centralized Event Handling:** Implemented scheduled `OutboxPublishers` avoiding failed network calls dropping business transactions.
- **Docker Compose Dependency Trees:** Utilized `depends_on` and network aliases to streamline deployments. 
- **The Takeaway:** Designing the data and event contracts upfront dramatically reduces communication errors during multi-service integration.

---

<!-- class: content -->

# 9. Project Demo

*(Live Application Switch)*

1. Start all containers via `docker-compose up`
2. Demonstrate User Registration in Postman and tracking the Async Customer Profile Creation 
3. Execute Shopping Cart population 
4. Trigger Checkout Request and observe automated background Event propagation
5. Review the Orders Database state directly.

---

<!-- class: content -->

# 10. How We Could Improve the Project

- **Deeper Authentication Framework:** Move beyond simple User validations and integrate an OAuth2 / OpenID connect Identity Server (like Keycloak) for cross-service JWT evaluation.
- **Distributed Tracing:** Integrate Spring Cloud Sleuth/Micrometer Tracing and Zipkin to easily log errors spanning across multiple services.
- **GraphQL for the Gateway:** Optimize front-end polling by implementing a backend-for-frontend (BFF) to join entity details in a single query.
- **Advanced Load Balancing:** Add multiple instances for robust horizontally scaled failovers testing.

---

<!-- class: content -->

# 11. Final Summary

- Delivered a robust, containerized **Advance Java Application**.
- Highlighted crucial enterprise patterns: API Gateways, Service Discovery, and Async Messaging.
- Solved data consistency complexities with the Outbox Event mapping.
- Positioned the system for cloud-native deployment with Docker workflows.

---

<!-- class: lead -->

# Thank You!

## Q & A

*Group 3 - System Design and Advanced Java Architecture.*
