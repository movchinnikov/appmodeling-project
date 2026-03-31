package com.appmod.order.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @Id
    private String number; // Order number

    @Column(nullable = false)
    private LocalDateTime ordered;

    private LocalDateTime shipped;

    private String shipTo;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Double total;

    private String accountId; // Reference to Account in Customer service

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderLineItem> lineItems = new ArrayList<>();

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    private Payment payment;
}
