package com.orderapp.partnerservice.dto.partner;

import lombok.Data;

@Data
public class ChangePhoneRequest {
    private String newPhone;
    private String otpCode;
}