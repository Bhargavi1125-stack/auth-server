package com.enterprise.auth.auth_server.service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.auth.auth_server.dto.LoginRequest;
import com.enterprise.auth.auth_server.dto.LoginResponse;
import com.enterprise.auth.auth_server.entity.RefreshToken;
import com.enterprise.auth.auth_server.entity.User;
import com.enterprise.auth.auth_server.repository.RefreshTokenRepository;
import com.enterprise.auth.auth_server.repository.UserRepository;

@Service
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final RefreshTokenRepository refreshTokenRepository;
	private final TokenBlacklistService tokenBlacklistService;

	public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,
			RefreshTokenRepository refreshTokenRepository, TokenBlacklistService tokenBlacklistService) {

		this.userRepository = userRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.refreshTokenRepository = refreshTokenRepository;
		this.tokenBlacklistService = tokenBlacklistService;
	}
	@Transactional
	public LoginResponse login(LoginRequest request) {

		User user = userRepository.findByUsername(request.getUsername())
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
			throw new RuntimeException("Invalid password");
		}

		if (!user.isEnabled()) {
			throw new RuntimeException("User disabled");
		}

		String accessToken = jwtService.generateToken(user);

		String refreshTokenValue = UUID.randomUUID().toString();

		RefreshToken refreshToken = new RefreshToken();
		refreshToken.setToken(refreshTokenValue);
		refreshToken.setUserId(user.getId());
		refreshToken.setExpiryDate(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7));
		refreshToken.setCreatedAt(new Date());
		refreshToken.setRevoked(false);
		refreshToken.setUsed(false);

		refreshTokenRepository.save(refreshToken);

		return new LoginResponse(accessToken, refreshTokenValue);
	}

	@Transactional
	public LoginResponse refreshToken(String refreshTokenValue) {

		RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
				.orElseThrow(() -> new RuntimeException("Invalid refresh token"));

		if (refreshToken.isRevoked()) {
			throw new RuntimeException("Refresh token revoked");
		}

		if (refreshToken.getExpiryDate().before(new Date())) {
			throw new RuntimeException("Refresh token expired");
		}

		if (refreshToken.isUsed()) {
			throw new RuntimeException("Refresh token reuse detected");
		}

		User user = userRepository.findById(refreshToken.getUserId())
				.orElseThrow(() -> new RuntimeException("User not found"));

		if (!user.isEnabled()) {
			throw new RuntimeException("User disabled");
		}

		refreshToken.setUsed(true);
		refreshToken.setRevoked(true);
		refreshTokenRepository.save(refreshToken);

		String newAccessToken = jwtService.generateToken(user);

		String newRefreshTokenValue = UUID.randomUUID().toString();

		RefreshToken newRefreshToken = new RefreshToken();
		newRefreshToken.setToken(newRefreshTokenValue);
		newRefreshToken.setUserId(user.getId());
		newRefreshToken.setCreatedAt(new Date());
		newRefreshToken.setExpiryDate(new Date(System.currentTimeMillis() + 1000L * 60 * 60 * 24 * 7));
		newRefreshToken.setRevoked(false);
		newRefreshToken.setUsed(false);

		refreshTokenRepository.save(newRefreshToken);

		return new LoginResponse(newAccessToken, newRefreshTokenValue);
	}

	public void logout(String refreshTokenValue, String accessToken) {

	    RefreshToken token = refreshTokenRepository.findByToken(refreshTokenValue)
	            .orElseThrow(() -> new RuntimeException("Invalid refresh token"));

	    token.setRevoked(true);
	    token.setUsed(true);
	    refreshTokenRepository.save(token);

	    String jti = jwtService.extractJti(accessToken);
	    long expiry = Math.max(jwtService.getRemainingTime(accessToken), 0);
	    try {
	        jti = jwtService.extractJti(accessToken);
	        expiry = Math.max(jwtService.getRemainingTime(accessToken), 0);
	    } catch (Exception e) {
	        throw new RuntimeException("Invalid access token");
	    }

	    tokenBlacklistService.blacklistToken(jti, expiry);
	}

	public void logoutAll(Long userId) {

		List<RefreshToken> tokens = refreshTokenRepository.findByUserId(userId);

		tokens.forEach(t -> {
			t.setRevoked(true);
			t.setUsed(true);
		});

		refreshTokenRepository.saveAll(tokens);
	}
}