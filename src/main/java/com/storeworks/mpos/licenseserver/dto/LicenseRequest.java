package com.storeworks.mpos.licenseserver.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class LicenseRequest {
    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotBlank(message = "Customer name is required")
    private String customerName;

    @NotBlank(message = "Company name is required")
    private String companyName;

    @NotNull(message = "Expiry date is required")
    private LocalDate expiryDate;

    @NotBlank(message = "Product version is required")
    private String productVersion;

    private List<String> allowedFeatures;

    private String hardwareId;

    @Positive(message = "Max users must be positive")
    private Integer maxUsers;

    @NotBlank(message = "License type is required")
    private String licenseType; // TRIAL, STANDARD, ENTERPRISE
}
