package com.asif047.Practice.service;

import com.asif047.Practice.entity.OtpToken;
import com.asif047.Practice.repository.OtpTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class OtpService {

    private final OtpTokenRepository otpTokenRepository;

    @Value("${otp.expiry-minutes}")
    private int otpExpiryMinutes;

    public String generateAndSaveOtp(String mobileNumber) {
        String otp = String.format("%06d", new Random().nextInt(999999));

        OtpToken otpToken = OtpToken.builder()
                .mobileNumber(mobileNumber)
                .otp(otp)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .used(false)
                .build();

        otpTokenRepository.save(otpToken);

        // TODO: Integrate with SMS gateway (Twilio, AWS SNS, etc.)
        System.out.println("OTP for " + mobileNumber + ": " + otp);

        return otp;
    }

    public boolean verifyOtp(String mobileNumber, String otp) {
        OtpToken otpToken = otpTokenRepository
                .findTopByMobileNumberOrderByIdDesc(mobileNumber)
                .orElseThrow(() -> new RuntimeException("OTP not found"));

        if (otpToken.isUsed()) throw new RuntimeException("OTP already used");
        if (otpToken.getExpiresAt().isBefore(LocalDateTime.now())) throw new RuntimeException("OTP expired");
        if (!otpToken.getOtp().equals(otp)) throw new RuntimeException("Invalid OTP");

        otpToken.setUsed(true);
        otpTokenRepository.save(otpToken);
        return true;
    }
}