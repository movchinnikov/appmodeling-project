package com.appmod.shopping;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
@EnableDiscoveryClient
public class ShoppingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShoppingApplication.class, args);
    }

    @Bean
    @LoadBalanced
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public org.springframework.amqp.core.TopicExchange orderEventsExchange() {
        return new org.springframework.amqp.core.TopicExchange("order-events-exchange");
    }

    @Bean
    public org.springframework.amqp.core.Queue orderPlacedQueue() {
        return new org.springframework.amqp.core.Queue("shopping-order-placed-queue");
    }

    @Bean
    public org.springframework.amqp.core.Binding orderPlacedBinding(
            org.springframework.amqp.core.Queue orderPlacedQueue,
            org.springframework.amqp.core.TopicExchange orderEventsExchange) {
        return org.springframework.amqp.core.BindingBuilder
                .bind(orderPlacedQueue)
                .to(orderEventsExchange)
                .with("OrderPlaced");
    }
}
