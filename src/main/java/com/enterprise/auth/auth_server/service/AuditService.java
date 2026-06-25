package com.enterprise.auth.auth_server.service;

import org.springframework.stereotype.Service;

import com.enterprise.auth.auth_server.entity.AuditLog;
import com.enterprise.auth.auth_server.repository.AuditLogRepository;

@Service
public class AuditService {

    private final AuditLogRepository repo;

    public AuditService(AuditLogRepository repo) {
        this.repo = repo;
    }

    public void log(String username,
                    Long tenantId,
                    String method,
                    String endpoint,
                    String status) {

        AuditLog log = new AuditLog();
        log.setUsername(username);
        log.setTenantId(tenantId);
        log.setMethod(method);
        log.setEndpoint(endpoint);
        log.setStatus(status);

        repo.save(log);
    }
}