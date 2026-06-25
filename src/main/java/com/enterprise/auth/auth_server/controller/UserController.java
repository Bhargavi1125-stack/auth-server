package com.enterprise.auth.auth_server.controller;

import com.enterprise.auth.auth_server.config.TenantContext;
import com.enterprise.auth.auth_server.entity.User;
import com.enterprise.auth.auth_server.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

   // @PreAuthorize("hasAnyRole('ADMIN','USER')")
    @GetMapping("/me")
    public ResponseEntity<?> getMe(Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Not authenticated"));
        }

        return ResponseEntity.ok(
                Map.of(
                        "username", authentication.getName(),
                        "authorities", authentication.getAuthorities()
                )
        );
    }

    @PreAuthorize("hasAuthority('READ')")
    @GetMapping("/all")
    public ResponseEntity<List<User>> getAllUsers() {

        Long tenantId = TenantContext.getTenantId();

        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }

        List<User> users = userRepository.findByTenantId(tenantId);

        return ResponseEntity.ok(users);
    }
}