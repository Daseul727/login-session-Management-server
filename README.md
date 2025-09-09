# Spring Boot 로그인 & 세션 관리 서버

JWT 기반 인증과 세션 관리를 제공하는 Spring Boot REST API 서버입니다.

## 실행 방법

### 1. 프로젝트 클론 
```bash
# git clone https://github.com/Daseul727/login-session-Management-server.git
git clone 
```

### 2. 애플리케이션 실행
```bash
# Gradle을 사용한 실행
./gradlew bootRun

# 또는 JAR 파일로 실행
./gradlew build
java -jar build/libs/demo-0.0.1-SNAPSHOT.jar
```

### 3. 애플리케이션 접속
- **서버 주소**: http://localhost:8080
- **H2 콘솔**: http://localhost:8080/h2-console (개발용)

## API 명세

### 인증 API

#### 1. 회원가입
```http
POST /api/auth/signup
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**응답:**
```json
{
  "message": "User registered successfully",
  "userId": 1,
  "email": "user@example.com"
}
```

#### 2. 로그인
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

**응답:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

#### 3. 토큰 갱신
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**응답:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

#### 4. 로그아웃
```http
POST /api/auth/logout
Content-Type: application/json

{
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

**응답:**
```json
{
  "message": "Logout successful"
}
```

### 사용자 API

#### 5. 사용자 정보 조회
```http
GET /api/user/me
Authorization: Bearer {accessToken}
```

**응답:**
```json
{
  "id": 1,
  "email": "user@example.com",
  "createdAt": "2024-01-01T00:00:00",
  "updatedAt": "2024-01-01T00:00:00"
}
```

## 의도 및 기술 선택 이유

### 요구사항
- JWT 기반 인증 시스템
- Access Token + Refresh Token 이중 토큰 구조
- 비밀번호 암호화 (BCrypt)
- 세션 관리 및 로그아웃 기능
- RESTful API 설계

### 기술 스택 선택 이유

#### **1. Spring Boot 3.5.5**
- **선택 이유**: 최신 버전의 Spring Boot로 안정성과 성능 향상
- **장점**: 자동 설정, 내장 서버, 프로덕션 준비 완료

#### **2. Spring Security**
- **선택 이유**: 엔터프라이즈급 보안 프레임워크
- **장점**: JWT 통합, 인증/인가 처리, CSRF 보호

#### **3. JPA (Spring Data JPA)**
- **선택 이유**: ORM을 통한 데이터베이스 추상화
- **장점**: SQL 작성 불필요, 객체-관계 매핑 자동화
- **대안 고려**: MyBatis (SQL 직접 제어가 필요한 경우)

#### **4. H2 Database (개발용)**
- **선택 이유**: 개발 및 테스트 환경에서 빠른 설정
- **장점**: 인메모리 DB, 별도 설치 불필요, 빠른 시작

#### **6. JWT (jjwt 라이브러리)**
- **선택 이유**: 무상태(Stateless) 인증 방식
- **장점**: 서버 확장성, 클라이언트 저장 가능, 표준화된 토큰

#### **7. BCrypt**
- **선택 이유**: 비밀번호 해싱의 업계 표준
- **장점**: Salt 자동 생성, 느린 해싱으로 브루트포스 공격 방어

## 프로젝트 구조

```
src/
├── main/
│   ├── java/com/example/user/demo/
│   │   ├── controller/          # API 컨트롤러
│   │   ├── service/            # 비즈니스 로직
│   │   ├── entity/             # JPA 엔티티
│   │   ├── repository/         # 데이터 접근 계층
│   │   ├── security/           # 보안 설정
│   │   ├── dto/               # 데이터 전송 객체
│   │   └── DemoApplication.java
│   └── resources/
│       ├── application.properties      # 개발 설정
│       └── application-mysql.properties # 프로덕션 설정
└── test/
    └── java/com/example/user/demo/
        └── service/            # 단위 테스트
```

## 테스트 방법

### 1. 모든 테스트 실행
```bash
# 전체 테스트 실행
./gradlew test

# 상세 로그와 함께 실행
./gradlew test --info
```

### 2. 특정 테스트 실행
```bash
# 특정 클래스만 테스트
./gradlew test --tests "PasswordEncodingTest"

# 특정 메서드만 테스트
./gradlew test --tests "PasswordEncodingTest.testPasswordEncoding"
```

### 3. 테스트 결과 확인
```bash
# HTML 리포트 열기 (macOS)
open build/reports/tests/test/index.html

# HTML 리포트 열기 (Linux/Windows)
# 브라우저에서 다음 URL 접속:
# file:///Users/kds/Desktop/workspace/demo/build/reports/tests/test/index.html
```

### 4. 테스트 커버리지 확인
```bash
# 테스트 커버리지 리포트 생성
./gradlew jacocoTestReport

# 커버리지 리포트 열기
open build/reports/jacoco/test/html/index.html
```

### 5. 테스트 종류별 설명

#### **단위 테스트 (Unit Tests)**
- `PasswordEncodingTest`: BCrypt 비밀번호 해싱 검증
- `JwtTokenProviderTest`: JWT 토큰 생성/검증/만료 테스트

#### **통합 테스트 (Integration Tests)**
- `AuthServiceTest`: Spring Boot 컨텍스트를 통한 전체 인증 플로우 테스트