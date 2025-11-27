package com.orderapp.partnerservice.entity.partnerdb;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "wallet_id", nullable = false)
    private String walletId;

    @Column(name = "order_id")
    private String orderId; // Có thể null nếu là nạp/rút tiền

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 20)
    private TransactionType type; // DEPOSIT, WITHDRAW, CREDIT, DEBIT

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_source", nullable = false, length = 30)
    private TransactionSource source; // VNPAY, BANK_TRANSFER, WALLET...

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private TransactionStatus status; // PENDING, SUCCESS, FAILED...

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(columnDefinition = "TEXT")
    private String evidence; // URL ảnh chứng từ

    // Lưu JSON dưới dạng String để đơn giản hóa (cần thư viện chuyên dụng nếu muốn map ra Object)
    @Column(name = "vnpay_data", columnDefinition = "jsonb")
    private String vnpayData;

    @Column(name = "ip_request", length = 45)
    private String ipRequest;

    @Column(name = "ip_ipn", length = 45)
    private String ipIpn;

    @Column(name = "is_manual")
    private Boolean isManual = false;

    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // --- ENUMS ---
    public enum TransactionType {
        DEPOSIT, WITHDRAW, CREDIT, DEBIT
    }

    public enum TransactionSource {
        VNPAY, BANK_TRANSFER, WALLET, ORDER, REFUND, MANUAL
    }

    public enum TransactionStatus {
        PENDING, SUCCESS, FAILED, REFUND, CANCELLED
    }
}