package com.asif047.Practice.repository;

import com.asif047.Practice.entity.RefreshToken;
import com.asif047.Practice.entity.User;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

    @Transactional
    @Modifying
    void deleteByUserId(Long userId);  // ← use userId instead of User object
}