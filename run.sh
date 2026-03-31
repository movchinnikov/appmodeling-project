#!/bin/bash

# Start infrastructure and services using Docker Compose
# Internal Maven builds will be performed by Docker
echo "Starting Docker build and containers (this may take a few minutes for the first build)..."

if docker-compose up --build -d; then
    echo "--------------------------------------------------------"
    echo "SUCCESS: Group3 Store Microservices System started!"
    echo "--------------------------------------------------------"
    echo "MAIN ENTRY POINT: http://localhost:8080"
    echo "--------------------------------------------------------"
    echo "Individual Service Hubs (for debugging):"
    echo "Eureka Dashboard: http://localhost:8761"
    echo "WebUser Hub:      http://localhost:8081/users"
    echo "Customer Hub:      http://localhost:8082/customers"
    echo "Shopping Hub:      http://localhost:8083/shopping/products"
    echo "Order Hub:         http://localhost:8084/orders"
    echo "RabbitMQ:          http://localhost:15672"
    echo "PostgreSQL (Host): localhost:5440"
    echo "--------------------------------------------------------"
    echo "Note: It takes ~30-60 seconds for services to register with Eureka."
else
    echo "--------------------------------------------------------"
    echo "ERROR: Docker containers failed to start. Please check the logs above."
    echo "--------------------------------------------------------"
    exit 1
fi
