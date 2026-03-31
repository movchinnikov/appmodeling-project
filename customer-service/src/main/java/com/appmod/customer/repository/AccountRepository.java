package com.appmod.customer.repository;

import com.appmod.customer.entity.Account;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class AccountRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Account account) {
        if (account.getId() == null) {
            entityManager.persist(account);
        } else {
            entityManager.merge(account);
        }
    }
}
