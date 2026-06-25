package com.enterprise.auth.auth_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.server.authorization.token.JwtEncodingContext;
import org.springframework.security.oauth2.server.authorization.token.OAuth2TokenCustomizer;

import com.enterprise.auth.auth_server.service.CustomUserDetailsService;

@Configuration
public class JwtClaimsCustomizer {

    private final CustomUserDetailsService userDetailsService;

    public JwtClaimsCustomizer(CustomUserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public OAuth2TokenCustomizer<JwtEncodingContext> tokenCustomizer() {

        return context -> {

            if (!"access_token".equals(context.getTokenType().getValue())) {
                return;
            }

            String username = context.getPrincipal().getName();

            var user = userDetailsService.getUserEntityByUsername(username);

            context.getClaims().claim("tenantId", user.getTenantId());

            context.getClaims().claim("roles",
                    user.getRoles().stream()
                            .map(r -> r.getRoleName())
                            .toList()
            );

            context.getClaims().claim("permissions",
                    user.getRoles().stream()
                            .flatMap(r -> r.getPermissions().stream())
                            .map(p -> p.getPermissionName())
                            .distinct()
                            .toList()
            );
        };
    }
}