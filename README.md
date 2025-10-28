# Kongal Backend

Spring Boot 기반의 RESTful API 백엔드 서버입니다.

## 주요 기능

- JWT 기반 사용자 인증 및 인가
- Refresh Token을 통한 토큰 갱신
- 사용자 회원가입 및 로그인
- Spring Security를 통한 보안 구현
- Swagger를 통한 API 문서화

## 기술 스택

### Backend
- **Java 21**
- **Spring Boot 3.5.5**
- **Spring Security** - 보안 및 인증/인가
- **Spring Data JPA** - ORM
- **Flyway** - 데이터베이스 마이그레이션

### Database
- **MySQL** (운영 환경)
- **H2** (개발 환경)

### Authentication
- **JWT (JSON Web Token)** - 토큰 기반 인증
- **BCrypt** - 비밀번호 암호화

### Documentation
- **Swagger/OpenAPI 3.0** - API 문서

### Build Tool
- **Gradle 8.x**

## 요구사항

- Java 21 이상
- MySQL 8.0 이상 (운영 환경)
- Gradle 8.x


### 주요 엔드포인트

#### 인증 (Authentication)

| Method | Endpoint | 설명 | 인증 필요 |
|--------|----------|------|-----------|
| POST | `/api/auth/register` | 회원가입 | X |
| POST | `/api/auth/login` | 로그인 | X |
| POST | `/api/auth/refresh` | 토큰 갱신 | X |
| POST | `/api/auth/logout` | 로그아웃 | O |
| GET | `/api/auth/me` | 내 정보 조회 | O |

#### 테스트 (Test)

| Method | Endpoint | 설명 | 인증 필요 |
|--------|----------|------|-----------|
| GET | `/api/test/public` | 공개 엔드포인트 | X |
| GET | `/api/test/protected` | 인증 필요 엔드포인트 | O |

### API 요청 예시

**회원가입**

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "nickname": "nickname"
  }'
```

**로그인**

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123"
  }'
```

**인증이 필요한 API 호출**

```bash
curl -X GET http://localhost:8080/api/auth/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## 프로젝트 구조

프로젝트는 Clean Architecture 원칙을 따릅니다:

```
src/main/java/com/study/common/kongal_back/
├── domain/                 # 비즈니스 로직 계층
│   ├── entity/            # 도메인 엔티티
│   ├── repository/        # 리포지토리 인터페이스
│   ├── service/           # 도메인 서비스 인터페이스
│   └── usecase/           # 유스케이스 (비즈니스 로직)
│
├── infrastructure/         # 인프라 계층
│   ├── repository/        # 리포지토리 구현체
│   └── service/           # 외부 서비스 구현체 (JWT, 암호화 등)
│
└── presentation/          # 프레젠테이션 계층
    ├── config/            # 설정 (Security, Swagger, JPA)
    ├── controller/        # REST 컨트롤러
    ├── dto/               # 요청/응답 DTO
    ├── exception/         # 예외 처리
    └── security/          # 보안 필터 등
```

## 데이터베이스

### 스키마

**users** - 사용자 정보
- id (PK)
- email (UNIQUE)
- password (암호화됨)
- nickname
- role (USER, ADMIN)
- created_at, updated_at

**refresh_tokens** - Refresh Token 관리
- id (PK)
- user_id (FK → users.id)
- token_hash (암호화된 토큰)
- expires_at
- revoked
- created_at

### 마이그레이션

Flyway를 사용하여 데이터베이스 스키마를 관리합니다.

마이그레이션 파일 위치: `src/main/resources/db/migration/`

- `V1__Create_users_table.sql` - 사용자 테이블 생성
- `V2__Create_refresh_tokens_table.sql` - Refresh Token 테이블 생성

## 개발 가이드

### 테스트 실행

```bash
./gradlew test
```

### 코드 스타일

- Java 코드 컨벤션 준수
- Lombok을 사용하여 보일러플레이트 코드 감소
- Clean Architecture 원칙에 따라 계층 분리

### 보안 고려사항

- JWT Secret Key는 최소 32자 이상의 안전한 랜덤 문자열 사용
- 비밀번호는 BCrypt로 암호화하여 저장
- Refresh Token은 SHA-256으로 해싱하여 저장
- CORS 설정 확인 필요 (현재 모든 출처 허용)

## 환경별 설정

### 개발 환경 (dev)
- H2 인메모리 데이터베이스 사용 가능
- SQL 로깅 활성화
- 포트: 8080

### 운영 환경 (prod)
- MySQL 데이터베이스 사용
- SQL 로깅 비활성화
- 포트: 80
- Flyway 마이그레이션 자동 실행

## 라이선스

이 프로젝트는 학습 목적으로 작성되었습니다.

## 문의

프로젝트에 대한 문의사항이 있으시면 이슈를 등록해주세요.
