package com.appmod.customer.repository;

import com.appmod.customer.entity.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public class CustomerRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Customer customer) {
        if (entityManager.find(Customer.class, customer.getId()) != null) {
            entityManager.merge(customer);
        } else {
            entityManager.persist(customer);
        }
    }

    public Optional<Customer> findById(String id) {
        return Optional.ofNullable(entityManager.find(Customer.class, id));
    }

    public List<Customer> findAll() {
        return entityManager.createQuery("SELECT c FROM Customer c", Customer.class).getResultList();
    }
}
