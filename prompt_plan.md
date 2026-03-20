# Appium 로컬 서버 프로젝트 계획

## 상태: 구현 완료

## 개요
Appium 앱 테스트를 위한 Kotlin Spring Boot 로컬 REST API 서버 + Appium E2E 테스트 인프라

## 기술 스택
- **서버**: Spring Boot 3.5.0 + Kotlin 1.9.25
- **빌드**: Gradle Kotlin DSL (멀티모듈)
- **테스트**: JUnit 5 + Appium Java Client 9.3.0
- **Java**: JDK 17

## 프로젝트 구조
```
appium/
├── server/              # Spring Boot REST API
│   └── src/main/kotlin/com/example/appium/
│       ├── Application.kt
│       ├── config/      # CORS, Exception handler
│       ├── controller/  # Health, Item CRUD
│       ├── service/     # ItemService (in-memory)
│       ├── model/       # Item data class
│       └── dto/         # Request/Response DTOs
├── appium-tests/        # Appium E2E 테스트
│   └── src/test/kotlin/com/example/appium/e2e/
│       ├── base/        # BaseTest, TestConfig
│       ├── pages/       # Page Object Model
│       └── tests/       # HealthCheck, CRUD 테스트
└── scripts/             # 실행 스크립트
```

## API 엔드포인트
- `GET /api/health` - 헬스체크
- `GET /api/v1/items` - 목록 조회
- `POST /api/v1/items` - 항목 생성
- `GET /api/v1/items/{id}` - 상세 조회
- `PUT /api/v1/items/{id}` - 수정
- `DELETE /api/v1/items/{id}` - 삭제

## 실행 방법
1. `./scripts/setup-env.sh` - 환경 확인
2. `./scripts/start-server.sh` - 서버 실행
3. `./scripts/start-appium.sh` - Appium 서버 실행
4. `./scripts/run-tests.sh` - 전체 테스트 실행
