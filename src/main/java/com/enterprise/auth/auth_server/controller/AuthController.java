package com.enterprise.auth.auth_server.controller;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.enterprise.auth.auth_server.dto.LoginRequest;
import com.enterprise.auth.auth_server.dto.LoginResponse;
import com.enterprise.auth.auth_server.dto.RefreshRequest;
import com.enterprise.auth.auth_server.service.AuthService;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    public ResponseEntity<LoginResponse> refresh(@RequestBody RefreshRequest request) {
        return ResponseEntity.ok(
                authService.refreshToken(request.getRefreshToken())
        );
    }
    @PostMapping("/logout")
    public ResponseEntity<String> logout(
            @RequestBody RefreshRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Missing or invalid token");
        }

        String accessToken = authHeader.substring(7);

        authService.logout(request.getRefreshToken(), accessToken);

        return ResponseEntity.ok("Logged out successfully");
    }
}