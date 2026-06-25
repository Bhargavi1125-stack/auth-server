package com.enterprise.auth.auth_server.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.enterprise.auth.auth_server.entity.AuditLog;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

}
