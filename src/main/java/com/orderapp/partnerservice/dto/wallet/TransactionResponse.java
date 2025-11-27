package com.orderapp.partnerservice.dto.wallet;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransactionResponse {
    private String id;
    private BigDecimal amount;
    private String type;
    private String source;
    private String status;
    private String description;
    private LocalDateTime transactionDate;
    private String orderId; // Để link sang đơn hàng
}