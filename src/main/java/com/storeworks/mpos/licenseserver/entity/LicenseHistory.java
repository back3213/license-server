package com.storeworks.mpos.licenseserver.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "license_history")
@Data
public class LicenseHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String customerId;

    @Column(columnDefinition = "TEXT")
    private String licenseKey;

    private LocalDate issueDate;
    private LocalDate expiryDate;

    private String productVersion;
    private String licenseType;
    private Integer maxUsers;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "generated_by")
    private String generatedBy; // 발급한 관리자

    private String status; // ACTIVE, EXPIRED, REVOKED

    @Column(columnDefinition = "TEXT")
    private String notes;

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
        if (status == null) {
            status = "ACTIVE";
        }
    }
}