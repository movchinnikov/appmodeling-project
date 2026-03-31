package com.appmod.customer.listener;

import com.appmod.customer.entity.Account;
import com.appmod.customer.entity.Customer;
import com.appmod.customer.repository.CustomerRepository;
import com.appmod.customer.service.UnitOfWork;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserEventListener {

    private final CustomerRepository customerRepository;
    private final UnitOfWork unitOfWork;
    private final ObjectMapper objectMapper;

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "customer-user-created-queue", durable = "true"),
            exchange = @Exchange(value = "user-events-exchange"),
            key = "UserCreated"
    ))
    public void handleUserCreated(String payload) {
        log.info("Received UserCreated event: {}", payload);
        try {
            JsonNode root = objectMapper.readTree(payload);
            String loginId = root.get("loginId").asText();

            unitOfWork.execute(() -> {
                if (customerRepository.findById(loginId).isEmpty()) {
                    Customer customer = Customer.builder()
                            .id(loginId)
                            .email(loginId + "@example.com") // Initial placeholder
                            .build();

                    Account account = Account.builder()
                            .customer(customer)
                            .open(LocalDateTime.now())
                            .isClosed(false)
                            .build();

                    customer.setAccount(account);
                    customerRepository.save(customer);
                    log.info("Initialized customer profile for user: {}", loginId);
                }
            });
        } catch (Exception e) {
            log.error("Failed to process UserCreated event", e);
        }
    }
}
