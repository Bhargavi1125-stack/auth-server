package com.enterprise.auth.auth_server.config;

import org.hibernate.Session;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;


@Component
public class HibernateFilterConfig {
	@PersistenceContext
    private EntityManager entityManager;

    @PostConstruct
    public void enableFilter() {
        Session session = entityManager.unwrap(Session.class);

        session.enableFilter("tenantFilter")
               .setParameter("tenantId", TenantContext.getTenantId());
    }


}
