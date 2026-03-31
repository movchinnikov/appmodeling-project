package com.appmod.order.repository;

import com.appmod.order.entity.Payment;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Payment payment) {
        if (payment.getId() == null) {
            entityManager.persist(payment);
        } else {
            entityManager.merge(payment);
        }
    }
}
