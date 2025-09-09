# 엔티티 관계 다이어그램 (ERD)

## 엔티티

### 1. User 엔티티
**테이블명:** `users`

| 컬럼명 | 데이터 타입 | 제약조건 | 설명         |
|--------|-------------|----------|------------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 사용자 고유 식별자 |
| email | VARCHAR | UNIQUE, NOT NULL | 이메일 주소     |
| password | VARCHAR | NOT NULL, MIN_LENGTH(6) | 비밀번호       |
| created_at | DATETIME | NOT NULL | 생성일        |
| updated_at | DATETIME | NOT NULL | 수정일        |


### 2. RefreshToken 엔티티
**테이블명:** `refresh_tokens`

| 컬럼명 | 데이터 타입 | 제약조건 | 설명        |
|--------|-------------|----------|-----------|
| id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | 리프레시 토큰 고유 식별자 |
| token | VARCHAR | UNIQUE, NOT NULL | 리프레시 토큰   |
| user_id | BIGINT | FOREIGN KEY, NOT NULL | 사용자 고유 식별자 |
| expires_at | DATETIME | NOT NULL | 토큰 만료일    |
| created_at | DATETIME | NOT NULL | 토큰 생성일    |
| is_revoked | BOOLEAN | DEFAULT FALSE | 토큰 취소 여부  |

## 관계

### User ↔ RefreshToken
- **타입:** 1:N (One-to-Many)
- **외래키:** `refresh_tokens.user_id` → `users.id`