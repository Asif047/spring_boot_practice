package com.asif047.Practice.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class OtpSendRequest {
    @NotBlank
    private String mobileNumber;
}
