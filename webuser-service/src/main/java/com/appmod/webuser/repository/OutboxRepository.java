package com.appmod.webuser.repository;

import com.appmod.webuser.entity.Outbox;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class OutboxRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(Outbox outbox) {
        if (outbox.getId() == null) {
            entityManager.persist(outbox);
        } else {
            entityManager.merge(outbox);
        }
    }

    public List<Outbox> findUnprocessed() {
        return entityManager.createQuery("SELECT o FROM Outbox o WHERE o.processedAt IS NULL", Outbox.class).getResultList();
    }
}
