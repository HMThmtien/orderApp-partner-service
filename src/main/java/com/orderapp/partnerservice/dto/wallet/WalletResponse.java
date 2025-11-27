package com.orderapp.partnerservice.dto.wallet;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class WalletResponse {
    private String id;
    private BigDecimal balance;
    // Không trả về access_code ở đây vì lý do bảo mật
}