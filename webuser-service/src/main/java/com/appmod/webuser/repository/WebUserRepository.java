package com.appmod.webuser.repository;

import com.appmod.webuser.entity.WebUser;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.List;

@Repository
public class WebUserRepository {

    @PersistenceContext
    private EntityManager entityManager;

    public void save(WebUser user) {
        if (entityManager.contains(user) || entityManager.find(WebUser.class, user.getLoginId()) != null) {
            entityManager.merge(user);
        } else {
            entityManager.persist(user);
        }
    }

    public Optional<WebUser> findById(String loginId) {
        return Optional.ofNullable(entityManager.find(WebUser.class, loginId));
    }

    public List<WebUser> findAll() {
        return entityManager.createQuery("SELECT w FROM WebUser w", WebUser.class).getResultList();
    }

    public void delete(WebUser user) {
        entityManager.remove(user);
    }
}
