package com.orderapp.partnerservice.dto.auth;

import lombok.Data;

@Data
public class VerifyOtpLoginRequest {
    private String phone;
    private String otpCode;
}