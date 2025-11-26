package com.orderapp.partnerservice.dto.auth;

import com.orderapp.partnerservice.dto.partner.PartnerDto;

public class AuthResponse {
    private String accessToken;

    public AuthResponse(String accessToken, PartnerDto user) {
        this.accessToken = accessToken;
    }

    public String getAccessToken() { return accessToken; }
    public void setAccessToken(String accessToken) { this.accessToken = accessToken; }

}
