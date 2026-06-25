package com.enterprise.auth.auth_server.filter;

import java.io.IOException;

import org.hibernate.Session;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.enterprise.auth.auth_server.config.TenantContext;
import com.enterprise.auth.auth_server.service.JwtService;

import io.jsonwebtoken.Claims;
import jakarta.persistence.EntityManager;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class TenantFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String tenantHeader = request.getHeader("X-Tenant-ID");

        if (tenantHeader != null && !tenantHeader.isEmpty()) {
            TenantContext.setTenantId(Long.parseLong(tenantHeader));
        }

        try {
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }
}
