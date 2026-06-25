package com.enterprise.auth.auth_server.dto;

import java.util.List;

public class UserProfileDto {
	 private String username;
	    private List<String> roles;
	    private List<String> permissions;
	    private Long tenantId;

	    public UserProfileDto(String username, List<String> roles, List<String> permissions, Long tenantId) {
	        this.username = username;
	        this.roles = roles;
	        this.permissions = permissions;
	        this.tenantId = tenantId;
	    }

	    public String getUsername() { return username; }
	    public List<String> getRoles() { return roles; }
	    public List<String> getPermissions() { return permissions; }
	    public Long getTenantId() { return tenantId; }
}
