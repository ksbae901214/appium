# APP 테스트 자동화 서비스 - 개발 현황 보고서

> 작성일: 2026-03-31
> NICE정보통신 IT본부 디지털개발실

---

## 1. 프로젝트 개요

| 항목 | 내용 |
|------|------|
| 프로젝트명 | APP 테스트 자동화 서비스 |
| 목적 | NICE정보통신 APP(AppPOS 등) 테스트를 Appium 기반으로 자동화 |
| 기반 문서 | PPT 기획서 ver 1.4, DB 스키마 문서 |
| 진행 상태 | Phase 1~3 완료, Phase 4~6 진행 예정 |

---

## 2. 기술 스택

| 구분 | 기술 | 버전 |
|------|------|------|
| 언어 | Kotlin | 1.9.25 |
| 프레임워크 | Spring Boot | 3.5.0 |
| 빌드 | Gradle Kotlin DSL | 멀티모듈 |
| DB | PostgreSQL | 16 |
| ORM | Spring Data JPA | Hibernate 6.x |
| 마이그레이션 | Flyway | 9.x |
| JDK | OpenJDK | 17 |
| 테스트 자동화 | Appium Java Client | 9.3.0 |
| 커넥션 풀 | HikariCP | max 25, min-idle 10 |

---

## 3. 시스템 아키텍처

### 3.1 멀티모듈 구조

```
appium/
├── common/                  # 공유 라이브러리 (JAR)
│   ├── entity/              # JPA 엔티티 8개
│   ├── repository/          # JpaRepository 8개
│   ├── model/               # 불변 data class
│   ├── dto/                 # Request/Response DTO
│   ├── util/                # IdGenerator (SU000001 포맷)
│   └── service/             # ScriptQueryService (조회 전용)
│
├── script-management/       # 관리서버 (port 9109)
│   ├── controller/          # ScriptController, ResultController, HealthController
│   ├── service/             # ScriptService (CRUD)
│   └── resources/
│       ├── static/index.html        # 웹 UI 대시보드
│       └── db/migration/V1__init.sql # Flyway 스키마
│
├── script-control/          # 제어서버 (port 9119)
│   ├── controller/          # ExecutionController, DeviceController, HealthController
│   └── service/             # ExecutionService, AppiumService
│
├── appium-tests/            # E2E 테스트
├── scripts/                 # 실행/등록 스크립트
└── docs/                    # 문서
```

### 3.2 모듈 의존성

```
script-management ──┐
                    ├──→ common (JAR)
script-control   ──┘
```

- **관리서버(9109)**: 웹 UI + 스크립트 CRUD + Flyway 마이그레이션
- **제어서버(9119)**: 테스트 실행/중지 + Appium 연동 + 기기 관리
- **common**: 엔티티, 리포지토리, DTO, 유틸리티 공유

---

## 4. DB 스키마

### 4.1 데이터베이스 정보

| 항목 | 값 |
|------|-----|
| DB명 | appium_test |
| DBMS | PostgreSQL 16 |
| 호스트 | localhost:5432 |
| 사용자 | 환경변수 `DB_USERNAME` (기본: kyusik) |
| 비밀번호 | 환경변수 `DB_PASSWORD` (기본: 빈값) |

### 4.2 테이블 구조 (8개)

| 테이블 | PK 형식 | 용도 | FK |
|--------|---------|------|-----|
| AT_SU_INFO | SU000001 | Suite 원장 | - |
| AT_SC_INFO | SC000001 | Scenario 원장 | SU_ID (CASCADE) |
| AT_JOB_INFO | JB000001 | Job 원장 | SC_ID (CASCADE) |
| AT_STEP | ST000001 | Step 원장 | JOB_ID (CASCADE) |
| AT_TEST_RESULT | RS000001 | 실행결과 | SU_ID |
| AT_STEP_RESULT | UUID(20자) | Step별 실행상세 | RESULT_ID (CASCADE) |
| AT_DEVICE_INFO | DV000001 | 기기 관리 | - |
| AT_EXEC_LOG | UUID(20자) | 실행 로그 | RESULT_ID (CASCADE) |

### 4.3 시퀀스 및 인덱스

- **시퀀스 6개**: SEQ_SU, SEQ_SC, SEQ_JB, SEQ_ST, SEQ_RESULT, SEQ_DEVICE
- **인덱스 9개**: IDX_SC_SU_ID, IDX_JOB_SC_ID, IDX_STEP_JOB_ID 등

### 4.4 공통 컬럼

모든 원장 테이블: `CREATED_AT`, `UPDATED_AT`, `CREATED_BY`, `UPDATED_BY`

---

## 5. API 명세

### 5.1 관리서버 API (port 9109)

#### Suite 관리
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/scripts/suites | Suite 목록 조회 |
| POST | /api/v1/scripts/suites | Suite 생성 |
| GET | /api/v1/scripts/suites/{id} | Suite 상세 조회 |
| PUT | /api/v1/scripts/suites/{id} | Suite 수정 |
| DELETE | /api/v1/scripts/suites/{id} | Suite 삭제 |

#### Scenario 관리
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/scripts/suites/{suiteId}/scenarios | Scenario 추가 |
| GET | /api/v1/scripts/scenarios/{id} | Scenario 상세 |
| PUT | /api/v1/scripts/scenarios/{id} | Scenario 수정 |
| DELETE | /api/v1/scripts/scenarios/{id} | Scenario 삭제 |

#### Job 관리
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/scripts/suites/{suiteId}/scenarios/{scenarioId}/jobs | Job 추가 |
| GET | /api/v1/scripts/jobs/{id} | Job 상세 |
| PUT | /api/v1/scripts/jobs/{id} | Job 수정 |
| DELETE | /api/v1/scripts/jobs/{id} | Job 삭제 |

#### Step 관리
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/scripts/suites/{suiteId}/scenarios/{scId}/jobs/{jobId}/steps | Step 추가 |
| GET | /api/v1/scripts/steps/{id} | Step 상세 |
| PUT | /api/v1/scripts/steps/{id} | Step 수정 |
| DELETE | /api/v1/scripts/steps/{id} | Step 삭제 |

#### 실행결과 조회
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/results | 실행결과 목록 |

### 5.2 제어서버 API (port 9119)

#### 실행 제어
| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | /api/v1/execution/run | 테스트 실행 시작 |
| POST | /api/v1/execution/stop/{id} | 실행 중지 |
| GET | /api/v1/execution/results | 실행결과 조회 |
| GET | /api/v1/execution/results/{id} | 특정 결과 조회 |

#### 기기 관리
| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | /api/v1/device/simulators | 시뮬레이터 목록 |
| GET | /api/v1/device/{id} | 기기 상세 |

---

## 6. 테스트 시나리오

### 6.1 계층 구조

```
Suite (앱 단위)
  └── Scenario (비즈니스 플로우)
        └── Job (작업 단계)
              └── Step (개별 액션/검증)
```

### 6.2 Step 유형

| 유형 | 설명 | 예시 |
|------|------|------|
| action | 앱 조작 | TAP, TAP_COORDINATE, SEND_KEYS, WAIT, SWIPE, LAUNCH_APP, ACTIVATE_APP, TERMINATE_APP |
| assert | 결과 검증 | ELEMENT_EXISTS, ELEMENT_VISIBLE |
| manual | 수동 개입 | 카드 리딩 대기, 서명 입력 대기 |

### 6.3 등록된 시나리오 (6개)

#### 결제 시나리오 (register-payment-scenarios.sh)

| # | 시나리오명 | Jobs | Steps | 플로우 |
|---|-----------|------|-------|--------|
| 1 | 리더기 결제 (1,000원) | 3 | 15 | 금액입력 → 리더기결제 → 카드리딩(30초) → 결제 → 메인복귀 |
| 2 | 리더기 결제 (54,000원 서명) | 3 | 18 | 금액입력 → 리더기결제 → 카드리딩(30초) → 결제 → 서명(4초) → 결제 → 메인복귀 |
| 3 | 현금영수증 (1,000원) | 3 | 15 | 금액입력 → 현금영수증 → 고객구분번호 수동입력(8초) → 발급 → 메인복귀 |
| 4 | 카메라 결제 (1,000원) | 3 | 17 | 금액입력 → 카메라결제 → 카드리딩(30초) → 결제하기 → 결제하기(2차) → 메인복귀 |

#### 영수증 시나리오 (register-receipt-scenarios.sh)

| # | 시나리오명 | Jobs | Steps | 플로우 |
|---|-----------|------|-------|--------|
| 5 | 영수증 재발행 - SMS | 4 | 18 | 메뉴 → 거래내역 → 영수증재발행 → SMS발송 → 메인복귀 |
| 6 | 영수증 재발행 - 이메일 | 4 | 18 | 메뉴 → 거래내역 → 영수증재발행 → 이메일발송 → 메인복귀 |

---

## 7. 실행 흐름

### 7.1 테스트 실행 프로세스

```
[웹 UI 실행 버튼 클릭]
    │
    ▼
[POST /execution/run → 제어서버 9119]
    │
    ├─ DB에 TestResult 생성 (상태: RUNNING)
    ├─ 즉시 resultId 반환
    └─ 비동기 Thread 시작
         │
         ▼
    [Appium 세션 생성 (localhost:4723)]
         │
         ▼
    [Step 순차 실행]
    ┌─ Step 액션 파싱 (TAP/WAIT/SEND_KEYS 등)
    ├─ Appium 드라이버로 실행
    ├─ Assert 검증 (있는 경우)
    ├─ 결과 저장 (S:성공 / F:실패 / E:에러)
    └─ 다음 Step으로
         │
         ▼
    [세션 종료 → 최종 상태 업데이트]
    (PASSED / FAILED / ERROR)
         │
         ▼
[UI 폴링(1초 간격)이 완료 감지 → 결과 표시]
```

### 7.2 요소 탐색 전략 (iOS)

Appium이 화면 요소를 찾는 순서:
1. accessibility id — 직접 매칭
2. XCUIElementTypeButton — 버튼에서 이름 검색
3. XCUIElementTypeStaticText — 텍스트 label 검색
4. XCUIElementTypeTextField — 입력 필드 검색

---

## 8. 웹 UI 기능

| 기능 | 설명 |
|------|------|
| Suite/Scenario 목록 | 트리 구조로 Suite → Scenario → Job → Step 표시 |
| Step 편집 | Step 추가/수정/삭제 |
| 시나리오 실행 | 시나리오별 실행 버튼 → 제어서버 호출 |
| 실행 결과 | 실시간 폴링으로 Step별 성공/실패/소요시간 표시 |
| 기기 설정 | 플랫폼, 기기명, OS 버전 입력 |

접속 URL: http://localhost:9109/

---

## 9. 실행 방법

### 9.1 사전 요구사항

```bash
# PostgreSQL 실행
brew services start postgresql@16

# DB 생성 (최초 1회)
createdb appium_test -U kyusik
```

### 9.2 서버 시작

```bash
# 방법 1: 동시 실행
./scripts/start-all.sh

# 방법 2: 개별 실행
./gradlew :script-management:bootRun   # 관리서버 (9109)
./gradlew :script-control:bootRun      # 제어서버 (9119)
```

### 9.3 시나리오 등록

```bash
bash scripts/register-payment-scenarios.sh    # 결제 시나리오 4개
bash scripts/register-receipt-scenarios.sh     # 영수증 시나리오 2개
```

### 9.4 환경변수

| 변수 | 기본값 | 설명 |
|------|--------|------|
| DB_USERNAME | kyusik | PostgreSQL 사용자 |
| DB_PASSWORD | (빈값) | PostgreSQL 비밀번호 |
| APPIUM_UDID | - | 테스트 기기 UDID |

---

## 10. 구현 완료 현황

### Phase 1: 기본 인프라 (완료)
- [x] Spring Boot 프로젝트 구성
- [x] PostgreSQL 연동 (HikariCP)
- [x] Flyway 마이그레이션
- [x] DB 스키마 8 테이블 + 시퀀스 + 인덱스

### Phase 2: 핵심 기능 (완료)
- [x] JPA 엔티티 8개 + Repository 8개
- [x] 포맷 ID 생성기 (SU000001 등)
- [x] ScriptService CRUD (인메모리 → JPA 전환)
- [x] ExecutionService DB 연동
- [x] 사용자 추적 (createdBy/updatedBy/executedBy)

### Phase 3: 아키텍처 고도화 (완료)
- [x] 멀티모듈 분리 (common + management + control)
- [x] 서버 분리 (관리 9109 + 제어 9119)
- [x] 웹 UI 대시보드
- [x] CORS 설정
- [x] 전역 예외 처리
- [x] 시나리오 등록 스크립트 (결제 4개 + 영수증 2개)

### Phase 4~6: 미구현

| Phase | 기능 | 상태 |
|-------|------|------|
| 4 | Manual Step (WAITING_MANUAL + 타임아웃 + 완료 API) | 미착수 |
| 5 | Android 지원 (UiAutomator2 + 플랫폼별 요소 탐색) | 미착수 |
| 5 | 기기 관리 API (AT_DEVICE_INFO CRUD + 상태 관리) | 미착수 |
| 6 | 스크린샷 캡처 (Step 실패 시 자동) | 미착수 |
| 6 | 실행 통계 대시보드 | 미착수 |
| 6 | 스크립트 복제 (Suite/Scenario deep copy) | 미착수 |

---

## 11. 관련 문서

| 문서 | 위치 | 설명 |
|------|------|------|
| 기획서 PPT | ~/Downloads/00.APP테스트자동화...ver1.4_260327.pptx | 원본 기획서 |
| DB 스키마 | ~/Downloads/DB스키마_20260326xlsx.xlsx | DB 설계 문서 |
| Gap 분석 | docs/gap-analysis-v1.4.md | 기획서 vs 구현 차이 분석 |
| 제품 명세 | .specify/spec.md | 제품 요구사항 (WHAT) |
| 구현 계획 | .specify/plan.md | 구현 방법 (HOW) |
| 태스크 목록 | .specify/tasks/ | 20개 구현 태스크 |

---

## 12. Git 이력

```
d55ffca feat: add step edit/delete + payment flow completion
2190e8d feat: add iOS simulator app install/launch automation
03d4899 feat: restructure to APP test automation service per PPT spec
0552d50 feat: add welcome UI page at root endpoint
078dec3 fix: return 404 instead of 500 for unknown routes
7361d2f init: appium local server project
```

**현재 브랜치**: main
