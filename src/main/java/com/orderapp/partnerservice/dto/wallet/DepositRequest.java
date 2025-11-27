package com.orderapp.partnerservice.dto.wallet;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class DepositRequest {
    private BigDecimal amount;
    // Sau này có thể thêm bankCode nếu tích hợp VNPAY thật
}