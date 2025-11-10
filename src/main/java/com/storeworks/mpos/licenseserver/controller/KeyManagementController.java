package com.storeworks.mpos.licenseserver.controller;


import com.storeworks.mpos.licenseserver.service.KeyManagementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/keys")
@Slf4j
public class KeyManagementController {

    @Autowired
    private KeyManagementService keyManagementService;

    /**
     * 키 재생성 (기존 키 백업 후)
     */
    @PostMapping("/regenerate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> regenerateKeys() {
        try {
            // 기존 키 백업
            backupExistingKeys();

            // 새 키 생성
            keyManagementService.generateKeyPair();

            return ResponseEntity.ok(Map.of(
                    "message", "Keys regenerated successfully",
                    "warning", "Old licenses will become invalid!",
                    "timestamp", LocalDateTime.now()
            ));
        } catch (Exception e) {
            log.error("Failed to regenerate keys", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * 공개키 다운로드 (클라이언트 배포용)
     */
    @GetMapping("/public-key")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadPublicKey() throws Exception {
        byte[] publicKey = keyManagementService.getPublicKeyBytes();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=public_key.der")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(publicKey);
    }

    /**
     * 공개키 정보 조회
     */
    @GetMapping("/info")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getKeyInfo() throws Exception {
        PublicKey publicKey = keyManagementService.loadPublicKey();

        // RSA 공개키에서 모듈러스와 지수 추출
        if (publicKey instanceof java.security.interfaces.RSAPublicKey) {
            java.security.interfaces.RSAPublicKey rsaKey =
                    (java.security.interfaces.RSAPublicKey) publicKey;

            return ResponseEntity.ok(Map.of(
                    "algorithm", publicKey.getAlgorithm(),
                    "format", publicKey.getFormat(),
                    "keySize", rsaKey.getModulus().bitLength(),
                    "publicExponent", rsaKey.getPublicExponent().toString(),
                    "publicKeyBase64", keyManagementService.getPublicKeyAsString()
            ));
        }

        return ResponseEntity.ok(Map.of(
                "algorithm", publicKey.getAlgorithm(),
                "format", publicKey.getFormat()
        ));
    }

    /**
     * 키 존재 여부 확인
     */
    @GetMapping("/exists")
    public ResponseEntity<?> checkKeysExist() {
        boolean exists = keyManagementService.keysExist();
        return ResponseEntity.ok(Map.of(
                "exists", exists,
                "message", exists ? "Keys found" : "No keys found"
        ));
    }

    private void backupExistingKeys() throws IOException {
        String timestamp = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String backupDir = "keys/backup_" + timestamp;

        Path backupPath = Paths.get(backupDir);
        Files.createDirectories(backupPath);

        // 기존 키 파일들 백업
        Path keysPath = Paths.get("keys");
        if (Files.exists(keysPath)) {
            Files.list(keysPath)
                    .filter(path -> !path.getFileName().toString().startsWith("backup_"))
                    .forEach(path -> {
                        try {
                            Path target = Paths.get(backupDir,
                                    path.getFileName().toString());
                            Files.copy(path, target);
                            log.info("Backed up: {} -> {}", path, target);
                        } catch (IOException e) {
                            log.error("Failed to backup: {}", path, e);
                        }
                    });
        }

        log.info("Keys backed up to: {}", backupDir);
    }
}