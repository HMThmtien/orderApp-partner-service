package com.orderapp.partnerservice.dto.address;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddressResponse {
    private String id;
    private String address;
    private String location;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private Boolean isDefault;
    private Boolean isBranchAddress;
    private String label;
    private String fullName;
    private String phone;
}