package com.appmod.shopping.service;

import com.appmod.shopping.entity.Product;
import com.appmod.shopping.repository.ProductRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final ProductRepository productRepository;
    private final UnitOfWork unitOfWork;

    @PostConstruct
    public void init() {
        unitOfWork.execute(() -> {
            if (productRepository.findAll().isEmpty()) {
                log.info("Populating shopping database with sample products...");
                
                Product p1 = Product.builder()
                        .id("PRD-001")
                        .name("MacBook Pro 16")
                        .supplier("Apple Inc.")
                        .description("High-performance laptop for professionals and power users.")
                        .price(2499.99)
                        .build();

                Product p2 = Product.builder()
                        .id("PRD-002")
                        .name("iPhone 15 Pro")
                        .supplier("Apple Inc.")
                        .description("Titanium body, A17 Pro chip, professional-grade cameras.")
                        .price(999.00)
                        .build();

                Product p3 = Product.builder()
                        .id("PRD-003")
                        .name("Sony WH-1000XM5")
                        .supplier("Sony")
                        .description("Industry-leading noise canceling wireless headphones.")
                        .price(349.00)
                        .build();

                Product p4 = Product.builder()
                        .id("PRD-004")
                        .name("Samsung 27' Monitor")
                        .supplier("Samsung")
                        .description("Crystal clear 4K resolution with HDR support.")
                        .price(299.50)
                        .build();

                Arrays.asList(p1, p2, p3, p4).forEach(productRepository::save);
                log.info("Successfully populated {} products.", 4);
            } else {
                log.info("Shopping database already contains products. Skipping initialization.");
            }
        });
    }
}
