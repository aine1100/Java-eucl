package com.backend.irire.Dto.Request;

import lombok.Data;

@Data
public class OtpVerificationRequest {
    private String email;
    private String otp;
}
