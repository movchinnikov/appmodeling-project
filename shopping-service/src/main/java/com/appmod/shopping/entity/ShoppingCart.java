package com.appmod.shopping.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "shopping_carts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShoppingCart {

    @Id
    private String loginId; // Links to WebUser login_id

    @Column(nullable = false)
    private LocalDateTime created;

    @Builder.Default
    @OneToMany(mappedBy = "cart", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LineItem> lineItems = new ArrayList<>();

    public double totalAmount() {
        return lineItems.stream().mapToDouble(item -> item.getPrice() * item.getQuantity()).sum();
    }
}
