package com.enterprise.auth.auth_server.config;

import com.enterprise.auth.auth_server.entity.Permission;
import com.enterprise.auth.auth_server.entity.Role;
import com.enterprise.auth.auth_server.entity.User;
import com.enterprise.auth.auth_server.repository.PermissionRepository;
import com.enterprise.auth.auth_server.repository.RoleRepository;
import com.enterprise.auth.auth_server.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository,
                           PermissionRepository permissionRepository,
                           UserRepository userRepository,
                           PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        Permission read = permissionRepository.findByPermissionName("READ")
                .orElseGet(() -> {
                    Permission p = new Permission();
                    p.setPermissionName("READ");
                    return permissionRepository.save(p);
                });

        Permission write = permissionRepository.findByPermissionName("WRITE")
                .orElseGet(() -> {
                    Permission p = new Permission();
                    p.setPermissionName("WRITE");
                    return permissionRepository.save(p);
                });

        Role admin = roleRepository.findByRoleName("ADMIN")
                .orElseGet(() -> {
                    Role r = new Role();
                    r.setRoleName("ADMIN");
                    r.setPermissions(Set.of(read, write));
                    return roleRepository.save(r);
                });

      
        if (userRepository.findByUsername("admin").isEmpty()) {

            User user = new User();
            user.setUsername("admin");
            user.setPassword(passwordEncoder.encode("1234"));
            user.setTenantId(1L);
            user.setRoles(Set.of(admin));

            userRepository.save(user);
        }
    }

}