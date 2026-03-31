package com.appmod.order.service;

import com.appmod.order.entity.Outbox;
import com.appmod.order.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxRepository outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishEvents() {
        List<Outbox> unprocessed = outboxRepository.findUnprocessed();
        for (Outbox event : unprocessed) {
            try {
                log.info("Publishing event: {} for aggregate: {}", event.getEventType(), event.getAggregateId());
                rabbitTemplate.convertAndSend("order-events-exchange", event.getEventType(), event.getPayload());
                event.setProcessedAt(LocalDateTime.now());
                outboxRepository.save(event);
            } catch (Exception e) {
                log.error("Failed to publish event: {} - {}", event.getId(), e.getMessage());
            }
        }
    }
}
