# APP 테스트 자동화 서비스

## 프로젝트 개요

NICE정보통신의 APP(AppPOS 등) 테스트를 Appium 기반으로 자동화하는 서비스.
PPT 기획서(ver 1.4)와 DB 스키마 문서를 기반으로 구현 중.

## 기술 스택

- **언어**: Kotlin 1.9.25
- **프레임워크**: Spring Boot 3.5.0
- **DB**: PostgreSQL 16 (로컬: `appium_test` DB, 사용자: `kyusik`)
- **ORM**: Spring Data JPA + Hibernate
- **마이그레이션**: Flyway
- **빌드**: Gradle Kotlin DSL (멀티모듈)
- **JDK**: 17

## 프로젝트 구조 (멀티모듈)

```
appium/
├── common/                  # 공유 라이브러리 모듈
│   └── src/main/kotlin/com/example/appium/common/
│       ├── entity/          # JPA 엔티티 8개 (AT_SU_INFO ~ AT_EXEC_LOG)
│       ├── repository/      # JpaRepository 8개
│       ├── model/           # TestModels.kt (불변 data class)
│       ├── dto/             # Request/Response DTO
│       ├── util/            # IdGenerator (SU000001 포맷)
│       └── service/         # ScriptQueryService (조회 전용)
│
├── script-management/       # 스크립트 관리 서버 (port 9109)
│   └── src/main/
│       ├── kotlin/.../management/
│       │   ├── ManagementApplication.kt
│       │   ├── config/      # CorsConfig, GlobalExceptionHandler
│       │   ├── controller/  # ScriptController, ResultController, HealthController
│       │   └── service/     # ScriptService (CRUD)
│       └── resources/
│           ├── application.yml          # port 9109, flyway.enabled=true
│           ├── static/index.html        # 웹 UI (대시보드)
│           └── db/migration/V1__init_schema.sql
│
├── script-control/          # 스크립트 제어 서버 (port 9119)
│   └── src/main/
│       ├── kotlin/.../control/
│       │   ├── ControlApplication.kt
│       │   ├── config/      # CorsConfig, GlobalExceptionHandler
│       │   ├── controller/  # ExecutionController, DeviceController, HealthController
│       │   └── service/     # ExecutionService, AppiumService
│       └── resources/
│           └── application.yml          # port 9119, flyway.enabled=false
│
├── server/                  # (레거시) 기존 단일 서버 - settings.gradle.kts에서 제외됨
├── appium-tests/            # E2E 테스트 (Appium Java Client)
├── scripts/                 # 실행 스크립트
│   ├── start-management.sh
│   ├── start-control.sh
│   └── start-all.sh
├── docs/                    # 문서
│   ├── gap-analysis-v1.4.md
│   ├── development-report.pptx
│   └── development-report.pdf
└── .specify/                # Spec-Kit 명세
    ├── spec.md              # 제품 명세서 (WHAT)
    ├── plan.md              # 구현 계획서 (HOW)
    └── tasks/               # 20개 태스크 (001~020)
```

## 서버 실행 방법

```bash
# PostgreSQL 실행 확인
brew services start postgresql@16

# 관리서버 (port 9109) - 웹 UI + 스크립트 CRUD + Flyway 마이그레이션
./gradlew :script-management:bootRun

# 제어서버 (port 9119) - 테스트 실행/중지 + 기기 관리
./gradlew :script-control:bootRun

# 둘 다 한번에
./scripts/start-all.sh
```

- **웹 UI**: http://localhost:9109/
- **관리 API**: http://localhost:9109/api/v1/scripts/suites
- **제어 API**: http://localhost:9119/api/v1/execution/run

## DB 설정

- DB명: `appium_test` (PostgreSQL 16, localhost:5432)
- 사용자: 환경변수 `DB_USERNAME` (기본: kyusik) / `DB_PASSWORD` (기본: 빈값)
- HikariCP: max-pool=25, min-idle=10, timeout=5s
- Flyway: 관리서버에서만 실행 (`V1__init_schema.sql`)

## DB 스키마 (8 테이블)

| 테이블 | PK 형식 | 용도 |
|--------|---------|------|
| AT_SU_INFO | SU000001 | Suite 원장 |
| AT_SC_INFO | SC000001 | Scenario 원장 (FK: SU_ID CASCADE) |
| AT_JOB_INFO | JB000001 | Job 원장 (FK: SC_ID CASCADE) |
| AT_STEP | ST000001 | Step 원장 (FK: JOB_ID CASCADE) |
| AT_TEST_RESULT | RS000001 | 실행결과 |
| AT_STEP_RESULT | UUID | Step별 실행상세 (FK: RESULT_ID CASCADE) |
| AT_DEVICE_INFO | DV000001 | 기기 관리 |
| AT_EXEC_LOG | UUID | 실행 로그 (FK: RESULT_ID CASCADE) |

- 시퀀스 6개: SEQ_SU, SEQ_SC, SEQ_JB, SEQ_ST, SEQ_RESULT, SEQ_DEVICE
- 인덱스 9개: IDX_SC_SU_ID, IDX_JOB_SC_ID 등
- 모든 원장: CREATED_AT, UPDATED_AT, CREATED_BY, UPDATED_BY 포함

## 주요 API

### 관리서버 (9109)
- `GET/POST /api/v1/scripts/suites` - Suite 목록/생성
- `GET/PUT/DELETE /api/v1/scripts/suites/{id}` - Suite 상세/수정/삭제
- `POST .../suites/{id}/scenarios` - Scenario 추가
- `POST .../scenarios/{id}/jobs` - Job 추가
- `POST .../jobs/{id}/steps` - Step 추가 (stepType: action/assert/manual)
- `GET /api/v1/results` - 실행결과 조회

### 제어서버 (9119)
- `POST /api/v1/execution/run` - 테스트 실행
- `POST /api/v1/execution/stop/{id}` - 실행 중지
- `GET /api/v1/execution/results` - 실행결과
- `GET /api/v1/device/simulators` - 시뮬레이터 목록

## 구현 상태

### 완료 (Phase 1~3)
- [x] PostgreSQL DB 연동 (HikariCP, Flyway)
- [x] DB 스키마 8 테이블 + 시퀀스 + 인덱스
- [x] JPA 엔티티 8개 + Repository 8개
- [x] 포맷 ID 생성 (SU000001 등)
- [x] ScriptService / ExecutionService DB 연동 (인메모리 → JPA)
- [x] 사용자 추적 (createdBy/updatedBy/executedBy)
- [x] 서버 분리 (management 9109 + control 9119 + common)
- [x] 웹 UI에서 제어서버 API 호출 연동

### 미완료 (Phase 4~6)
- [ ] Manual Step 구현 (WAITING_MANUAL + 타임아웃 + 완료 API)
- [ ] Android 지원 (UiAutomator2 + 플랫폼별 요소 탐색)
- [ ] 기기 관리 API (AT_DEVICE_INFO CRUD + 상태 관리)
- [ ] 스크린샷 캡처 (Step 실패 시 자동)
- [ ] 실행 통계 대시보드
- [ ] 스크립트 복제 (Suite/Scenario deep copy)

## 기획 문서 위치

- 원본 PPT: `/Users/kyusik/Downloads/00.APP테스트자동화 서비스 프로젝트_ver1.4_260327.pptx`
- 원본 DB 스키마: `/Users/kyusik/Downloads/DB스키마_20260326xlsx.xlsx`
- Gap 분석: `docs/gap-analysis-v1.4.md`
- Spec-Kit 명세: `.specify/spec.md`
- 구현 계획: `.specify/plan.md`
- 태스크: `.specify/tasks/` (001~020, index.md)

## 참고사항

- `server/` 모듈은 레거시. `settings.gradle.kts`에서 제외됨. 삭제 가능
- 웹 UI의 execution API는 `CONTROL_API = 'http://localhost:9119'`으로 제어서버 직접 호출
- AppiumService의 UDID는 환경변수 `APPIUM_UDID`에서 조회 (하드코딩 제거)
- SampleDataInitializer는 `@Profile("sample")`로 비활성화됨
