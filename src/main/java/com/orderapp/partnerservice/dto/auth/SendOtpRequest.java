package com.orderapp.partnerservice.dto.auth;

import lombok.Data;

@Data
public class SendOtpRequest {
    private String phone;
}