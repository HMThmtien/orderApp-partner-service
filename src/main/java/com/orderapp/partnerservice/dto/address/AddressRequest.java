package com.orderapp.partnerservice.dto.address;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class AddressRequest {
    private String address;
    private String location; // "lat,lng"
    private BigDecimal latitude;
    private BigDecimal longitude;

    private Boolean isDefault;
    private Boolean isBranchAddress;
    private Boolean isPickupAddress;
    private Boolean isReturnAddress;

    private String label;
    private String fullName;
    private String phone;
}