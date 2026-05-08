package com.asif047.Practice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpVerifyRequest {
    @NotBlank
    private String mobileNumber;
    @NotBlank
    private String otp;
}