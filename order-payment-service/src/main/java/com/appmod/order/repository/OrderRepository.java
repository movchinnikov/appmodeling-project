package com.appmod.order.repository;

import com.appmod.order.entity.Order;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public class OrderRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Order order) {
        if (entityManager.find(Order.class, order.getNumber()) != null) {
            entityManager.merge(order);
        } else {
            entityManager.persist(order);
        }
    }

    public Optional<Order> findByNumber(String number) {
        return Optional.ofNullable(entityManager.find(Order.class, number));
    }

    public List<Order> findAllByAccountId(String accountId) {
        return entityManager.createQuery("SELECT o FROM Order o WHERE o.accountId = :accountId", Order.class)
                .setParameter("accountId", accountId)
                .getResultList();
    }

    public List<Order> findAll() {
        return entityManager.createQuery("SELECT o FROM Order o", Order.class).getResultList();
    }
}
