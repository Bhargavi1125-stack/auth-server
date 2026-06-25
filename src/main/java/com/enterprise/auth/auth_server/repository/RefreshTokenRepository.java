package com.enterprise.auth.auth_server.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.enterprise.auth.auth_server.entity.RefreshToken;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

	Optional<RefreshToken> findByToken(String token);

	List<RefreshToken> findByUserId(Long userId);

	List<RefreshToken> findByUserIdAndRevokedFalse(Long userId);

	void deleteByExpiryDateBefore(java.util.Date date);
}