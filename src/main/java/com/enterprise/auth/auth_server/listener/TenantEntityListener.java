package com.enterprise.auth.auth_server.listener;

import com.enterprise.auth.auth_server.config.TenantContext;
import com.enterprise.auth.auth_server.entity.TenantAware;

import jakarta.persistence.PrePersist;

public class TenantEntityListener {
	  @PrePersist
	    public void setTenant(Object entity) {

	        if (entity instanceof TenantAware tenantEntity) {

	            Long tenantId = TenantContext.getTenantId();

	            if (tenantId != null) {
	                tenantEntity.setTenantId(tenantId);
	            }
	        }
	    }

}
