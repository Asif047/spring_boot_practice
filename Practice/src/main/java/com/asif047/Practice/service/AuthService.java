package com.asif047.Practice.service;

import com.asif047.Practice.dto.AuthResponse;
import com.asif047.Practice.dto.RegisterRequest;
import com.asif047.Practice.entity.RefreshToken;
import com.asif047.Practice.entity.User;
import com.asif047.Practice.repository.RefreshTokenRepository;
import com.asif047.Practice.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtService jwtService;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;

    @Value("${jwt.refresh-token-expiry}")
    private long refreshTokenExpiry;

    // ─── Register ──────────────────────────────────────────────────────────
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.USER)
                .build();

        userRepository.save(user);
        return buildAuthResponse(user, user.getEmail());
    }

    // ─── Email / Password Login ────────────────────────────────────────────
    @Transactional
    public AuthResponse loginWithEmailPassword(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid credentials");
        }

        return buildAuthResponse(user, email);
    }

    // ─── OTP: Send ─────────────────────────────────────────────────────────
    @Transactional
    public void sendOtp(String mobileNumber) {
        userRepository.findByMobileNumber(mobileNumber)
                .orElseGet(() -> userRepository.save(
                        User.builder().mobileNumber(mobileNumber).build()));

        otpService.generateAndSaveOtp(mobileNumber);
    }

    // ─── OTP: Verify ───────────────────────────────────────────────────────
    @Transactional
    public AuthResponse verifyOtp(String mobileNumber, String otp) {
        otpService.verifyOtp(mobileNumber, otp);

        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return buildAuthResponse(user, mobileNumber);
    }

    // ─── Refresh Token ─────────────────────────────────────────────────────
    @Transactional
    public AuthResponse refreshAccessToken(String refreshTokenStr) {
        RefreshToken stored = refreshTokenRepository.findByToken(refreshTokenStr)
                .orElseThrow(() -> new RuntimeException("Refresh token not found"));

        if (stored.getExpiresAt().isBefore(Instant.now())) {
            refreshTokenRepository.delete(stored);
            throw new RuntimeException("Refresh token expired. Please login again.");
        }

        User user = stored.getUser();
        String identifier = user.getEmail() != null ? user.getEmail() : user.getMobileNumber();
        String newAccessToken = jwtService.generateAccessToken(identifier);

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(refreshTokenStr)
                .build();
    }

    // ─── Private: Build Response ───────────────────────────────────────────
    @Transactional
    public AuthResponse buildAuthResponse(User user, String identifier) {
        String accessToken = jwtService.generateAccessToken(identifier);
        String refreshTokenStr = UUID.randomUUID().toString();

        // Delete old refresh token first and flush immediately
        refreshTokenRepository.deleteByUserId(user.getId());
        refreshTokenRepository.flush();  // ← force DELETE to execute before INSERT

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenStr)
                .user(user)
                .expiresAt(Instant.now().plusMillis(refreshTokenExpiry))
                .build();

        refreshTokenRepository.save(refreshToken);

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshTokenStr)
                .tokenType("Bearer")
                .build();
    }
}