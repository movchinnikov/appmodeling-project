package com.appmod.order.repository;

import com.appmod.order.entity.OrderProduct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(OrderProduct product) {
        if (entityManager.find(OrderProduct.class, product.getId()) != null) {
            entityManager.merge(product);
        } else {
            entityManager.persist(product);
        }
    }

    public Optional<OrderProduct> findById(String id) {
        return Optional.ofNullable(entityManager.find(OrderProduct.class, id));
    }
}
