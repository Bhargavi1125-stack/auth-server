package com.enterprise.auth.auth_server.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

@MappedSuperclass
public class BaseEntity {
	 @Column(name = "tenant_id", nullable = false)
	    private Long tenantId;

	    public Long getTenantId() {
	        return tenantId;
	    }

	    public void setTenantId(Long tenantId) {
	        this.tenantId = tenantId;
	    }

}
