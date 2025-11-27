package com.orderapp.partnerservice.entity.partnerdb;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "partner_id", nullable = false)
    private Partner partner;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(nullable = false, length = 100)
    private String location; // "lat,lng" - Ví dụ: "21.0285,105.8542"

    @Column(precision = 10, scale = 8)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 8)
    private BigDecimal longitude;

    // --- Cờ trạng thái ---
    @Column(name = "is_default")
    private Boolean isDefault = false;

    @Column(name = "is_branch_address")
    private Boolean isBranchAddress = false;

    @Column(name = "is_pickup_address")
    private Boolean isPickupAddress = false;

    @Column(name = "is_return_address")
    private Boolean isReturnAddress = false;

    // --- Thông tin liên hệ ---
    @Column(length = 100)
    private String label; // Nhà riêng, Công ty...

    @Column(name = "full_name")
    private String fullName;

    @Column(length = 20)
    private String phone;

    // --- Timestamps ---
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}