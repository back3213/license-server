package com.storeworks.mpos.licenseserver.initializer;


import com.storeworks.mpos.licenseserver.service.KeyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class KeyInitializer implements ApplicationRunner {

    @Autowired
    private KeyManagementService keyManagementService;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        log.info("Checking for encryption keys...");

        // 키가 없으면 자동 생성
        if (!keyManagementService.keysExist()) {
            log.warn("No keys found. Generating new key pair...");
            keyManagementService.generateKeyPair();
            log.info("New key pair generated successfully!");
        } else {
            log.info("Existing keys found.");

            // 키 로드 테스트
            try {
                keyManagementService.loadPrivateKey();
                keyManagementService.loadPublicKey();
                log.info("Keys loaded and verified successfully!");
            } catch (Exception e) {
                log.error("Failed to load keys: {}", e.getMessage());
                throw new IllegalStateException(
                        "Cannot start application: Failed to load encryption keys", e);
            }
        }
    }
}