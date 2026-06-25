package com.enterprise.auth.auth_server.service;

import com.enterprise.auth.auth_server.config.TenantContext;
import com.enterprise.auth.auth_server.entity.User;
import com.enterprise.auth.auth_server.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	public CustomUserDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Long tenantId = TenantContext.getTenantId();

		User user = userRepository.findByUsernameAndTenantId(username, tenantId)
		        .orElseThrow(() -> new RuntimeException("User not found in this tenant"));

	    var authorities = java.util.stream.Stream.concat(

	            
	            user.getRoles() == null
	                    ? java.util.stream.Stream.empty()
	                    : user.getRoles().stream()
	                        .map(role -> {
	                            String roleName = role.getRoleName();
	                            if (!roleName.startsWith("ROLE_")) {
	                                roleName = "ROLE_" + roleName;
	                            }
	                            return new SimpleGrantedAuthority(roleName);
	                        }),

	            
	            user.getRoles() == null
	                    ? java.util.stream.Stream.empty()
	                    : user.getRoles().stream()
	                        .filter(r -> r.getPermissions() != null)
	                        .flatMap(r -> r.getPermissions().stream())
	                        .map(p -> new SimpleGrantedAuthority(p.getPermissionName()))
	    ).toList();

	    return new org.springframework.security.core.userdetails.User(
	            user.getUsername(),
	            user.getPassword(),
	            authorities
	    );
	}
	public User getUserEntityByUsername(String username) {
	    return userRepository.findByUsername(username)
	            .orElseThrow(() -> new RuntimeException("User not found"));
	}
}