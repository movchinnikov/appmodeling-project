package com.appmod.shopping.service;

import com.appmod.shopping.repository.ShoppingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderPlacedListener {

    private final ShoppingRepository shoppingRepository;
    private final UnitOfWork unitOfWork;

    @RabbitListener(queues = "shopping-order-placed-queue")
    @Transactional
    public void onOrderPlaced(String payload) {
        try {
            log.info("Received OrderPlaced event. Clearing cart for message: {}", payload);
            
            // Payload is simple JSON with loginId: {"loginId":"..."}
            String loginId = extractLoginId(payload);
            
            if (loginId != null) {
                unitOfWork.execute(() -> {
                    shoppingRepository.deleteByLoginId(loginId);
                    log.info("Successfully cleared cart for user: {}", loginId);
                    return null;
                });
            }
        } catch (Exception e) {
            log.error("Failed to process OrderPlaced event: {}", e.getMessage());
        }
    }

    private String extractLoginId(String payload) {
        // Very basic JSON extraction without adding object mapper for simplicity
        if (payload != null && payload.contains("\"loginId\":\"")) {
            int start = payload.indexOf("\"loginId\":\"") + 11;
            int end = payload.indexOf("\"", start);
            return payload.substring(start, end);
        }
        return null;
    }
}
