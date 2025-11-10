package com.storeworks.mpos.licenseserver.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.FileNotFoundException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.*;
import java.security.spec.KeySpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

@Service
@Slf4j
public class KeyManagementService {

    private static final String KEY_ALGORITHM = "RSA";
    private static final int KEY_SIZE = 2048;
    private static final String KEYS_DIR = "keys";

    @Value("${license.key.password:}")
    private String keyPassword;

    /**
     * 최초 1회 실행: RSA 키 쌍 생성
     */
    public void generateKeyPair() throws Exception {
        log.info("Generating RSA key pair...");

        // 1. 키 쌍 생성
        KeyPairGenerator keyGen = KeyPairGenerator.getInstance(KEY_ALGORITHM);
        keyGen.initialize(KEY_SIZE);
        KeyPair keyPair = keyGen.generateKeyPair();

        // 2. keys 디렉토리 생성
        Path keysPath = Paths.get(KEYS_DIR);
        if (!Files.exists(keysPath)) {
            Files.createDirectories(keysPath);
        }

        // 3. 개인키 저장 (암호화)
        if (keyPassword != null && !keyPassword.isEmpty()) {
            saveEncryptedPrivateKey(
                    keyPair.getPrivate(),
                    keyPassword,
                    KEYS_DIR + "/private_key.enc"
            );
            log.info("Encrypted private key saved: {}/private_key.enc", KEYS_DIR);
        } else {
            // 암호화 없이 저장 (개발용, 권장하지 않음)
            Files.write(
                    Paths.get(KEYS_DIR + "/private_key.der"),
                    keyPair.getPrivate().getEncoded()
            );
            log.warn("Private key saved WITHOUT encryption: {}/private_key.der", KEYS_DIR);
        }

        // 4. 공개키 저장
        Files.write(
                Paths.get(KEYS_DIR + "/public_key.der"),
                keyPair.getPublic().getEncoded()
        );
        log.info("Public key saved: {}/public_key.der", KEYS_DIR);

        // 5. PEM 포맷으로도 저장 (사람이 읽기 쉬운 형태)
        savePEMKey(keyPair.getPublic(), KEYS_DIR + "/public_key.pem", "PUBLIC");

        log.info("Key pair generation completed!");
    }

    /**
     * 키가 존재하는지 확인
     */
    public boolean keysExist() {
        return Files.exists(Paths.get(KEYS_DIR + "/private_key.enc")) ||
                Files.exists(Paths.get(KEYS_DIR + "/private_key.der"));
    }

    /**
     * 개인키 로드
     */
    public PrivateKey loadPrivateKey() throws Exception {
        Path encryptedPath = Paths.get(KEYS_DIR + "/private_key.enc");
        Path derPath = Paths.get(KEYS_DIR + "/private_key.der");

        if (Files.exists(encryptedPath)) {
            log.debug("Loading encrypted private key");
            return loadEncryptedPrivateKey(encryptedPath.toString(), keyPassword);
        } else if (Files.exists(derPath)) {
            log.debug("Loading unencrypted private key");
            byte[] keyBytes = Files.readAllBytes(derPath);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(keyBytes);
            KeyFactory kf = KeyFactory.getInstance(KEY_ALGORITHM);
            return kf.generatePrivate(spec);
        } else {
            throw new FileNotFoundException("Private key not found in " + KEYS_DIR);
        }
    }

    /**
     * 공개키 로드
     */
    public PublicKey loadPublicKey() throws Exception {
        Path publicKeyPath = Paths.get(KEYS_DIR + "/public_key.der");
        if (!Files.exists(publicKeyPath)) {
            throw new FileNotFoundException("Public key not found: " + publicKeyPath);
        }

        byte[] keyBytes = Files.readAllBytes(publicKeyPath);
        X509EncodedKeySpec spec = new X509EncodedKeySpec(keyBytes);
        KeyFactory kf = KeyFactory.getInstance(KEY_ALGORITHM);
        return kf.generatePublic(spec);
    }

    /**
     * 공개키를 Base64 문자열로 반환 (클라이언트 배포용)
     */
    public String getPublicKeyAsString() throws Exception {
        PublicKey publicKey = loadPublicKey();
        return Base64.getEncoder().encodeToString(publicKey.getEncoded());
    }

    /**
     * 공개키 바이트 배열 반환
     */
    public byte[] getPublicKeyBytes() throws Exception {
        return Files.readAllBytes(Paths.get(KEYS_DIR + "/public_key.der"));
    }

    // 암호화된 개인키 저장
    private void saveEncryptedPrivateKey(PrivateKey privateKey,
                                         String password,
                                         String filename) throws Exception {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16];
        random.nextBytes(salt);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secret);
        byte[] iv = cipher.getIV();
        byte[] encryptedKey = cipher.doFinal(privateKey.getEncoded());

        byte[] combined = new byte[salt.length + iv.length + encryptedKey.length];
        System.arraycopy(salt, 0, combined, 0, salt.length);
        System.arraycopy(iv, 0, combined, salt.length, iv.length);
        System.arraycopy(encryptedKey, 0, combined, salt.length + iv.length,
                encryptedKey.length);

        Files.write(Paths.get(filename), combined);
    }

    // 암호화된 개인키 로드
    private PrivateKey loadEncryptedPrivateKey(String filename, String password)
            throws Exception {
        byte[] fileData = Files.readAllBytes(Paths.get(filename));

        byte[] salt = new byte[16];
        byte[] iv = new byte[12];
        byte[] encryptedKey = new byte[fileData.length - salt.length - iv.length];

        System.arraycopy(fileData, 0, salt, 0, salt.length);
        System.arraycopy(fileData, salt.length, iv, 0, iv.length);
        System.arraycopy(fileData, salt.length + iv.length,
                encryptedKey, 0, encryptedKey.length);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 65536, 256);
        SecretKey tmp = factory.generateSecret(spec);
        SecretKey secret = new SecretKeySpec(tmp.getEncoded(), "AES");

        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        GCMParameterSpec parameterSpec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, secret, parameterSpec);
        byte[] decryptedKey = cipher.doFinal(encryptedKey);

        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(decryptedKey);
        KeyFactory kf = KeyFactory.getInstance(KEY_ALGORITHM);
        return kf.generatePrivate(keySpec);
    }

    // PEM 포맷 저장
    private void savePEMKey(Key key, String filename, String type) throws Exception {
        String encoded = Base64.getEncoder().encodeToString(key.getEncoded());

        StringBuilder pem = new StringBuilder();
        pem.append("-----BEGIN ").append(type).append(" KEY-----\n");

        for (int i = 0; i < encoded.length(); i += 64) {
            int end = Math.min(i + 64, encoded.length());
            pem.append(encoded, i, end).append("\n");
        }

        pem.append("-----END ").append(type).append(" KEY-----\n");

        Files.writeString(Paths.get(filename), pem.toString());
    }
}