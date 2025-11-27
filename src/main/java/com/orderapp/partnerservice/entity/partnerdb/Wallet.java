package com.orderapp.partnerservice.entity.partnerdb;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "wallets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Wallet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @OneToOne
    @JoinColumn(name = "partner_id", referencedColumnName = "id")
    private Partner partner;

    @Column(columnDefinition = "DECIMAL(12, 2) DEFAULT 0.00")
    private BigDecimal balance;

    @Column(name = "access_code", length = 6)
    private String accessCode;

    // Các trường khác như failed_attempts, lockout_until... (để sau)

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}