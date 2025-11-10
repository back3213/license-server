package com.storeworks.mpos.licenseserver.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LicenseInfo {
    private String customerId;
    private String customerName;
    private String companyName;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate issueDate;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate expiryDate;

    private String productVersion;
    private List<String> allowedFeatures;
    private String hardwareId;
    private Integer maxUsers;
    private String licenseType; // TRIAL, STANDARD, ENTERPRISE
}