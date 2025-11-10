package com.storeworks.mpos.licenseserver.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LicenseResponse {
    private String licenseKey;
    private LicenseInfo licenseInfo;
    private LocalDateTime generatedAt;
    private String message;
}