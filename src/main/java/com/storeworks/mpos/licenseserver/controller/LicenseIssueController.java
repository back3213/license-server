package com.storeworks.mpos.licenseserver.controller;


import com.storeworks.mpos.licenseserver.dto.LicenseInfo;
import com.storeworks.mpos.licenseserver.dto.LicenseRequest;
import com.storeworks.mpos.licenseserver.dto.LicenseResponse;
import com.storeworks.mpos.licenseserver.entity.Customer;
import com.storeworks.mpos.licenseserver.entity.LicenseHistory;
import com.storeworks.mpos.licenseserver.repository.LicenseHistoryRepository;
import com.storeworks.mpos.licenseserver.service.CustomerService;
import com.storeworks.mpos.licenseserver.service.LicenseGeneratorService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/license")
@Slf4j
public class LicenseIssueController {

    @Autowired
    private LicenseGeneratorService licenseService;

    @Autowired
    private CustomerService customerService;

    @Autowired
    private LicenseHistoryRepository licenseHistoryRepository;

    /**
     * 라이선스 발급
     */
    @PostMapping("/generate")
    public ResponseEntity<LicenseResponse> generateLicense(
            @Valid @RequestBody LicenseRequest request,
            Authentication authentication) throws Exception {

        log.info("License generation requested for customer: {}",
                request.getCustomerId());

        // 1. 고객 정보 확인 또는 생성
        Customer customer = customerService.getCustomer(request.getCustomerId())
                .orElseGet(() -> {
                    Customer newCustomer = new Customer();
                    newCustomer.setCustomerId(request.getCustomerId());
                    newCustomer.setCustomerName(request.getCustomerName());
                    newCustomer.setCompanyName(request.getCompanyName());
                    return customerService.createCustomer(newCustomer);
                });

        // 2. 라이선스 정보 생성
        LicenseInfo licenseInfo = LicenseInfo.builder()
                .customerId(request.getCustomerId())
                .customerName(request.getCustomerName())
                .companyName(request.getCompanyName())
                .issueDate(LocalDate.now())
                .expiryDate(request.getExpiryDate())
                .productVersion(request.getProductVersion())
                .allowedFeatures(request.getAllowedFeatures())
                .hardwareId(request.getHardwareId())
                .maxUsers(request.getMaxUsers())
                .licenseType(request.getLicenseType())
                .build();

        // 3. 라이선스 키 생성
        String licenseKey = licenseService.generateLicense(licenseInfo);

        // 4. 라이선스 히스토리 저장
        LicenseHistory history = new LicenseHistory();
        history.setCustomerId(request.getCustomerId());
        history.setLicenseKey(licenseKey);
        history.setIssueDate(licenseInfo.getIssueDate());
        history.setExpiryDate(licenseInfo.getExpiryDate());
        history.setProductVersion(request.getProductVersion());
        history.setLicenseType(request.getLicenseType());
        history.setMaxUsers(request.getMaxUsers());
        history.setGeneratedBy(authentication.getName());
        history.setStatus("ACTIVE");
        licenseHistoryRepository.save(history);

        // 5. 응답 생성
        LicenseResponse response = LicenseResponse.builder()
                .licenseKey(licenseKey)
                .licenseInfo(licenseInfo)
                .generatedAt(LocalDateTime.now())
                .message("License generated successfully")
                .build();

        log.info("License generated successfully for customer: {}",
                request.getCustomerId());

        return ResponseEntity.ok(response);
    }

    /**
     * 라이선스 검증 (테스트용)
     */
    @PostMapping("/verify")
    public ResponseEntity<LicenseInfo> verifyLicense(
            @RequestBody String licenseKey) throws Exception {

        log.info("License verification requested");

        LicenseInfo info = licenseService.verifyLicense(licenseKey);

        return ResponseEntity.ok(info);
    }

    /**
     * 고객별 라이선스 히스토리 조회
     */
    @GetMapping("/history/{customerId}")
    public ResponseEntity<List<LicenseHistory>> getLicenseHistory(
            @PathVariable String customerId) {

        List<LicenseHistory> history = licenseHistoryRepository
                .findByCustomerIdOrderByGeneratedAtDesc(customerId);

        return ResponseEntity.ok(history);
    }

    /**
     * 라이선스 상태 업데이트
     */
    @PutMapping("/history/{id}/status")
    public ResponseEntity<LicenseHistory> updateLicenseStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        LicenseHistory history = licenseHistoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "License history not found: " + id));

        history.setStatus(status);
        LicenseHistory updated = licenseHistoryRepository.save(history);

        log.info("License status updated: {} -> {}", id, status);

        return ResponseEntity.ok(updated);
    }
}