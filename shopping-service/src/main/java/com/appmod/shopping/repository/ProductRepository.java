package com.appmod.shopping.repository;

import com.appmod.shopping.entity.Product;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public class ProductRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Product product) {
        if (entityManager.find(Product.class, product.getId()) != null) {
            entityManager.merge(product);
        } else {
            entityManager.persist(product);
        }
    }

    public List<Product> findAll() {
        return entityManager.createQuery("SELECT p FROM Product p", Product.class).getResultList();
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(entityManager.find(Product.class, id));
    }
}
