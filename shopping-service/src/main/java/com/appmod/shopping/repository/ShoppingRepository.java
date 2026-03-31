package com.appmod.shopping.repository;

import com.appmod.shopping.entity.ShoppingCart;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ShoppingRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(ShoppingCart cart) {
        if (entityManager.find(ShoppingCart.class, cart.getLoginId()) != null) {
            entityManager.merge(cart);
        } else {
            entityManager.persist(cart);
        }
    }

    public Optional<ShoppingCart> findByLoginId(String loginId) {
        return Optional.ofNullable(entityManager.find(ShoppingCart.class, loginId));
    }

    public void deleteByLoginId(String loginId) {
        ShoppingCart cart = entityManager.find(ShoppingCart.class, loginId);
        if (cart != null) {
            entityManager.remove(cart);
        }
    }
}
