# Asynchronous Data Flows Documentation

Our microservices architecture uses **RabbitMQ** and the **Outbox Pattern** to ensure data consistency and high performance by decoupling non-critical background tasks from the main user request.

## 1. User Registration Flow (WebUser → Customer)

When a new user registers, we want their profile in the `Customer` service to be created automatically, but we don't want to block the registration if the Customer service is slow or down.

- **Trigger**: New user registration in `WebUser Service`.
- **Mechanism**: 
  - `WebUserService` saves the user and a recorded event to the `outbox` table in the same database transaction.
  - A background `OutboxPublisher` picks up the `UserCreated` event and sends it to the `user-events-exchange` in RabbitMQ.
- **Consumer**: 
  - `Customer Service` listens to the `customer-user-created-queue`.
  - Upon receiving the message, it automatically creates a `Customer` profile and a financial `Account` for the user.
- **Benefit**: Ensures the user is registered immediately, even if downstream profile creation takes a few extra seconds.

## 2. Order Fulfillment Flow (Order-Payment → Shopping)

When an order is successfully paid, the shopping cart must be cleared. This is done asynchronously to ensure the user sees their "Order Successful" screen as quickly as possible.

- **Trigger**: Successful payment/order placement in `Order-Payment Service`.
- **Mechanism**:
  - `OrderService` saves the order and an `OrderPlaced` outbox event.
  - The `OutboxPublisher` sends this event to the `order-events-exchange` in RabbitMQ.
- **Consumer**:
  - `Shopping Service` listens to the `shopping-order-placed-queue`.
  - Upon receipt, the `OrderPlacedListener` deletes the user's `ShoppingCart` from the database.
- **Benefit**: Decouples the order/payment logic from the shopping cart logic, improving overall system responsiveness.

## Why use the Outbox Pattern?
Standard RabbitMQ publishing can fail if the broker is down. The **Outbox Pattern** ensures that we only publish messages *after* our local database transaction succeeds, and we retry publishing until the message is safely in the queue. This guarantees **at-least-once delivery**.
