package com.storeworks.mpos.licenseserver.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.storeworks.mpos.licenseserver.dto.LicenseInfo;
import com.storeworks.mpos.licenseserver.exception.LicenseException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;

@Service
@Slf4j
public class LicenseGeneratorService {

    @Autowired
    private KeyManagementService keyManagementService;

    /**
     * 라이선스 생성
     */
    public String generateLicense(LicenseInfo info) throws Exception {
        try {
            // 1. 개인키 로드
            PrivateKey privateKey = keyManagementService.loadPrivateKey();

            // 2. 라이선스 정보를 JSON으로 직렬화
            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            String licenseJson = mapper.writeValueAsString(info);

            log.debug("License JSON: {}", licenseJson);

            // 3. Base64 인코딩
            String encodedData = Base64.getEncoder()
                    .encodeToString(licenseJson.getBytes(StandardCharsets.UTF_8));

            // 4. 서명 생성
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(privateKey);
            signature.update(encodedData.getBytes(StandardCharsets.UTF_8));
            byte[] digitalSignature = signature.sign();
            String encodedSignature = Base64.getEncoder()
                    .encodeToString(digitalSignature);

            // 5. 라이선스 키 생성 (데이터 + 서명)
            String licenseKey = encodedData + "." + encodedSignature;

            log.info("License generated for customer: {}", info.getCustomerId());

            return licenseKey;

        } catch (Exception e) {
            log.error("Failed to generate license: {}", e.getMessage(), e);
            throw new LicenseException("Failed to generate license", e);
        }
    }

    /**
     * 라이선스 검증 (테스트용)
     */
    public LicenseInfo verifyLicense(String licenseKey) throws Exception {
        try {
            // 1. 라이선스 키 파싱
            String[] parts = licenseKey.split("\\.");
            if (parts.length != 2) {
                throw new LicenseException("Invalid license format");
            }

            String encodedData = parts[0];
            String encodedSignature = parts[1];

            // 2. 공개키로 서명 검증
            byte[] data = encodedData.getBytes(StandardCharsets.UTF_8);
            byte[] signature = Base64.getDecoder().decode(encodedSignature);

            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initVerify(keyManagementService.loadPublicKey());
            sig.update(data);

            if (!sig.verify(signature)) {
                throw new LicenseException("Invalid license signature");
            }

            // 3. 라이선스 정보 추출
            String licenseJson = new String(
                    Base64.getDecoder().decode(encodedData),
                    StandardCharsets.UTF_8
            );

            ObjectMapper mapper = new ObjectMapper();
            mapper.registerModule(new JavaTimeModule());
            LicenseInfo info = mapper.readValue(licenseJson, LicenseInfo.class);

            log.info("License verified for customer: {}", info.getCustomerId());

            return info;

        } catch (Exception e) {
            log.error("License verification failed: {}", e.getMessage(), e);
            throw new LicenseException("License verification failed", e);
        }
    }
}