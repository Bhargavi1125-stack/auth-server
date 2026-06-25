package com.enterprise.auth.auth_server.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.enterprise.auth.auth_server.service.TokenBlacklistService;

@RestController
@RequestMapping("/test")
public class RedisTestController {
	  private final TokenBlacklistService tokenBlacklistService;

	    public RedisTestController(TokenBlacklistService tokenBlacklistService) {
	        this.tokenBlacklistService = tokenBlacklistService;
	    }

	    @GetMapping("/redis")
	    public String testRedis() {

	        tokenBlacklistService.blacklistToken("test123", 60);

	        boolean result = tokenBlacklistService.isBlacklisted("test123");

	        return "Redis working: " + result;
	    }

}
