# License Server

Spring Boot 기반 라이선스 발급 및 관리 서버

## 주요 기능

- RSA 키 쌍 자동 생성
- 라이선스 발급 및 서명
- 라이선스 히스토리 관리
- 고객 정보 관리
- 공개키 다운로드

## 사전 요구사항

- Java 11 이상
- Maven 3.6 이상

## 실행 방법

### 1. 환경변수 설정
```bash
# Linux/Mac
export LICENSE_KEY_PASSWORD="StoreWorst2025!234"

# Windows
set LICENSE_KEY_PASSWORD=StoreWorks2025!234
```

### 2. 애플리케이션 실행
```bash
# Maven으로 실행
./mvnw spring-boot:run

# 또는 JAR 빌드 후 실행
./mvnw clean package
java -jar target/license-server-1.0.0.jar
```

### 3. 접속 정보

- API 서버: http://localhost:8080
- H2 콘솔: http://localhost:8080/h2-console
    - JDBC URL: `jdbc:h2:file:./data/licensedb`
    - Username: `sa`
    - Password: (빈칸)

## API 사용법

### 인증

모든 API는 Basic Authentication을 사용합니다:
- Username: `admin`
- Password: `admin123`

### 주요 API 엔드포인트

#### 1. 라이선스 발급
```bash
curl -X POST http://localhost:8080/api/license/generate \
  -u admin:admin123 \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST001",
    "customerName": "홍길동",
    "companyName": "테스트회사",
    "expiryDate": "2025-12-31",
    "productVersion": "1.0.0",
    "allowedFeatures": ["FEATURE_A", "FEATURE_B"],
    "maxUsers": 10,
    "licenseType": "STANDARD"
  }'
```

#### 2. 공개키 다운로드
```bash
curl -X GET http://localhost:8080/api/admin/keys/public-key \
  -u admin:admin123 \
  -o public_key.der
```

#### 3. 키 정보 조회
```bash
curl -X GET http://localhost:8080/api/admin/keys/info \
  -u admin:admin123
```

#### 4. 라이선스 히스토리 조회
```bash
curl -X GET http://localhost:8080/api/license/history/CUST001 \
  -u admin:admin123
```

## 프로젝트 구조
```
license-server/
├── src/main/java/com/yourcompany/license/
│   ├── LicenseServerApplication.java
│   ├── config/
│   │   └── SecurityConfig.java
│   ├── controller/
│   │   ├── LicenseIssueController.java
│   │   ├── KeyManagementController.java
│   │   └── CustomerController.java
│   ├── service/
│   │   ├── LicenseGeneratorService.java
│   │   ├── KeyManagementService.java
│   │   └── CustomerService.java
│   ├── dto/
│   │   ├── LicenseInfo.java
│   │   ├── LicenseRequest.java
│   │   └── LicenseResponse.java
│   ├── entity/
│   │   ├── Customer.java
│   │   └── LicenseHistory.java
│   ├── repository/
│   │   ├── CustomerRepository.java
│   │   └── LicenseHistoryRepository.java
│   └── exception/
│       ├── LicenseException.java
│       └── GlobalExceptionHandler.java
├── src/main/resources/
│   ├── application.yml
│   ├── application-dev.yml
│   └── application-prod.yml
├── keys/                    # 자동 생성됨
│   ├── private_key.enc     # 암호화된 개인키
│   ├── public_key.der      # 공개키 (DER)
│   └── public_key.pem      # 공개키 (PEM)
├── data/                    # 자동 생성됨
│   └── licensedb.mv.db     # H2 데이터베이스
└── logs/                    # 자동 생성됨
    └── license-server.log  # 애플리케이션 로그
```

## 보안 주의사항

1. **개인키 보호**: `keys/private_key.*` 파일은 절대 외부에 노출하지 마세요
2. **비밀번호 관리**: 환경변수로 안전하게 관리하세요
3. **프로덕션 설정**: `application-prod.yml` 사용 시 DB와 로그 경로를 적절히 변경하세요
4. **사용자 인증**: 실제 운영 시 DB 기반 사용자 인증으로 변경하세요

## 배포
```bash
# 프로덕션 프로파일로 실행
java -jar target/license-server-1.0.0.jar --spring.profiles.active=prod
```

## 라이선스

Proprietary# license-server
