package com.appmod.order.service;

import com.appmod.order.entity.*;
import com.appmod.order.repository.OrderRepository;
import com.appmod.order.repository.OutboxRepository;
import com.appmod.order.repository.PaymentRepository;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxRepository outboxRepository;
    private final PaymentRepository paymentRepository;
    private final UnitOfWork unitOfWork;

    public Try<Order> placeOrder(Order order) {
        return Try.of(() -> unitOfWork.execute(() -> {
            order.setNumber(UUID.randomUUID().toString().substring(0, 8).toUpperCase());
            order.setOrdered(LocalDateTime.now());
            order.setStatus(OrderStatus.NEW);
            
            orderRepository.save(order);

            Outbox outbox = Outbox.builder()
                    .aggregateId(order.getNumber())
                    .aggregateType("Order")
                    .eventType("OrderPlaced")
                    .payload(String.format("{\"orderNumber\":\"%s\", \"total\":%f}", order.getNumber(), order.getTotal()))
                    .createdAt(LocalDateTime.now())
                    .build();
            outboxRepository.save(outbox);

            return order;
        }));
    }

    public Try<Payment> processPayment(String orderNumber, String details) {
        return Try.of(() -> unitOfWork.execute(() -> {
            Order order = orderRepository.findByNumber(orderNumber)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            Payment payment = Payment.builder()
                    .order(order)
                    .paid(LocalDateTime.now())
                    .total(order.getTotal())
                    .details(details)
                    .build();

            paymentRepository.save(payment);
            order.setStatus(OrderStatus.CLOSED);
            orderRepository.save(order);

            return payment;
        }));
    }

    public java.util.List<Order> getOrdersByAccount(String accountId) { 
        return orderRepository.findAllByAccountId(accountId); 
    } 
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
}
