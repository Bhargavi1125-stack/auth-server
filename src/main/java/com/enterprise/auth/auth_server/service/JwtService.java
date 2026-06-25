package com.enterprise.auth.auth_server.service;

import com.enterprise.auth.auth_server.entity.Permission;
import com.enterprise.auth.auth_server.entity.Role;
import com.enterprise.auth.auth_server.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Base64;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {

    @Value("${jwt.secret}")
    private String secretKey;

    private Key getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

   
    public String generateToken(User user) {

        String jti = UUID.randomUUID().toString();

        List<String> roles = user.getRoles()
                .stream()
                .map(Role::getRoleName)
                .toList();

        List<String> permissions = user.getRoles()
                .stream()
                .flatMap(r -> r.getPermissions().stream())
                .map(Permission::getPermissionName)
                .distinct()
                .toList();
        System.out.println("USER = " + user.getUsername());
        System.out.println("ROLES = " + roles);
        System.out.println("PERMISSIONS = " + permissions);

        return Jwts.builder()
                .claim("jti", jti)
                .claim("roles", roles)
                .claim("permissions", permissions)
                .claim("tenantId", user.getTenantId())
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
       
      
    }

   
    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username != null
                && username.equals(userDetails.getUsername())
                && !isTokenExpired(token);
    }
    private boolean isTokenExpired(String token) {
        return extractAllClaims(token)
                .getExpiration()
                .before(new Date());
    }

    public Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

   
    public String extractJti(String token) {
        return extractAllClaims(token).get("jti", String.class);
    }

    public long getRemainingTime(String token) {
        Date expiration = extractAllClaims(token).getExpiration();
        return (expiration.getTime() - System.currentTimeMillis()) / 1000;
    }

    public String generateRefreshToken() {
        return UUID.randomUUID().toString();
    }
    public Long extractTenantId(String token) {
        Claims claims = extractAllClaims(token);
        return claims.get("tenantId", Long.class);
    }
    public List<String> extractRoles(String token) {
        Claims claims = extractAllClaims(token);

        Object rolesObj = claims.get("roles");

        if (rolesObj == null) return List.of();

        return ((List<?>) rolesObj)
                .stream()
                .map(String::valueOf)
                .toList();
    }
    public List<String> extractPermissions(String token) {
        Claims claims = extractAllClaims(token);

        Object permsObj = claims.get("permissions");

        if (permsObj == null) return List.of();

        return ((List<?>) permsObj)
                .stream()
                .map(String::valueOf)
                .toList();
    }
}