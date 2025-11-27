package com.orderapp.partnerservice.dto.auth;

import lombok.Data;

@Data
public class LoginRequest {
    private String phone;
    private String password;
}
