// src/main/java/com/orderapp/partnerservice/service/auth/AuthService.java
package com.orderapp.partnerservice.service.auth;

import com.orderapp.partnerservice.dto.auth.*;

public interface AuthService {
    AuthResponse login(LoginRequest request);

    AuthResponse refreshToken(RefreshTokenRequest request);

    String sendOtpLogin(SendOtpRequest request);

    AuthResponse loginWithOtp(VerifyOtpLoginRequest request);
}

