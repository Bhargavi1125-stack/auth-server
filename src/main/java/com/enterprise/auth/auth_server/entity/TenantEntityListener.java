package com.enterprise.auth.auth_server.entity;

import com.enterprise.auth.auth_server.config.TenantContext;

import jakarta.persistence.PrePersist;

public class TenantEntityListener {
	   @PrePersist
	    public void setTenant(Object entity) {

	        if (entity instanceof TenantAware tenantAware) {

	            Long tenantId = TenantContext.getTenantId();

	            if (tenantId != null) {
	                tenantAware.setTenantId(tenantId);
	            }
	        }
	    }

}
