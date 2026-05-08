package com.asif047.Practice.repository;

import com.asif047.Practice.entity.OtpToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OtpTokenRepository extends JpaRepository<OtpToken, Long> {
    Optional<OtpToken> findTopByMobileNumberOrderByIdDesc(String mobileNumber);
}