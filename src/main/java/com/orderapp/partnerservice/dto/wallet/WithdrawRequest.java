package com.orderapp.partnerservice.dto.wallet;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    private BigDecimal amount;
    private String bankName;
    private String bankAccount;
    private String bankAccountName;
    private String accessCode; // Mã bảo mật ví để xác nhận rút
}