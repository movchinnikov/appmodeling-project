package com.appmod.shopping.service;

import com.appmod.shopping.client.WebUserClient;
import com.appmod.shopping.entity.LineItem;
import com.appmod.shopping.entity.Product;
import com.appmod.shopping.entity.ShoppingCart;
import com.appmod.shopping.repository.ProductRepository;
import com.appmod.shopping.repository.ShoppingRepository;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ShoppingService {

    private final ShoppingRepository shoppingRepository;
    private final ProductRepository productRepository;
    private final WebUserClient webUserClient;
    private final UnitOfWork unitOfWork;

    public Try<ShoppingCart> getCart(String loginId) {
        return Try.of(() -> unitOfWork.execute(() -> {
            return shoppingRepository.findByLoginId(loginId)
                    .orElseGet(() -> {
                        ShoppingCart newCart = ShoppingCart.builder()
                                .loginId(loginId)
                                .created(LocalDateTime.now())
                                .build();
                        shoppingRepository.save(newCart);
                        return newCart;
                    });
        }));
    }

    public Try<Void> addToCart(String loginId, String productId, Integer quantity) {
        return Try.run(() -> unitOfWork.execute(() -> {
            ShoppingCart cart = shoppingRepository.findByLoginId(loginId)
                    .orElseThrow(() -> new RuntimeException("Cart not found"));
            
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            Optional<LineItem> existingItem = cart.getLineItems().stream()
                    .filter(item -> item.getProduct().getId().equals(productId))
                    .findFirst();

            if (existingItem.isPresent()) {
                existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
            } else {
                LineItem newItem = LineItem.builder()
                        .cart(cart)
                        .product(product)
                        .quantity(quantity)
                        .price(product.getPrice())
                        .build();
                cart.getLineItems().add(newItem);
            }
            shoppingRepository.save(cart);
        }));
    }

    public List<Product> getAllProducts() {
        return unitOfWork.execute(() -> productRepository.findAll());
    }
}
