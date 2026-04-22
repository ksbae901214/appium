# APP 테스트 자동화 서비스 - 개발 계획

## 현재 계획 (확정: 2026-04-22)

### 배경

v0.5 API 스펙 (`APPAUTOTEST_API_v0.5_0421_17_46_f.xlsx`)과 Oracle 테이블 정의서 (`APPAUTOTEST_DB_ORACLE_테이블정의서_v0.1_260421.xlsx`) 기반으로 **아키텍처 재정의**. Phase 1~3에서 구현한 70%+ 코드가 신규 스펙과 호환되지 않아 폐기하고 v0.5 정렬로 재구축.

### 6가지 근본 변경

| # | 현재 | 신규 (v0.5) |
|---|---|---|
| 1 | Suite 4계층 (Suite→Scenario→Job→Step) | **App 3계층** (App→Scenario→Job→Step), Suite 폐기 |
| 2 | Step에 selector 직접 박기 | **AT_LOCATOR_INFO 분리** (AOS_VALUE + IOS_VALUE 동시 관리) |
| 3 | PostgreSQL | **H2 Oracle 모드 (개발) + Oracle (운영)** |
| 4 | AT_TEST_RESULT + AT_STEP_RESULT + AT_EXEC_LOG | **AT_PLAN_STATUS 단일 상태 머신** (init/testing/done, 마지막 실패 step만 기록) |
| 5 | script-control이 Appium 직접 실행 | **autotest_agent (별도 저장소)가 실행**. 제어서버는 5 API만 제공 |
| 6 | 인증 없음 | **USER_KEY → AUTH_TOKEN 발급/검증**, 1001 만료 시 /Login 재발급 |

### 확정 의사결정 (Q1~Q6)

| # | 결정 |
|---|---|
| Q1 | **H2 Oracle 모드** 개발 + Oracle 운영. `jdbc:h2:mem:test;MODE=Oracle;DB_CLOSE_DELAY=-1` + Spring profile로 분기 |
| Q2 | 기존 Suite/TestResult/StepResult/ExecLog 관련 코드 및 `server` 레거시 모듈 **전면 폐기** |
| Q3 | Manual Step은 autotest_agent 내부에서 **N초 고정 WAIT**. 웹 UI 수동완료 버튼은 구현 범위 제외 |
| Q4 | v0.5 스펙 따라감. Step 단위 결과·스크린샷·통계 대시보드 **범위에서 제외** (PPT ver 1.4 충돌 감수) |
| Q5 | AUTH_TOKEN은 `/Login` 호출 시 신규 발급. 만료 시 `INVALID_TOKEN`(1001) → 에이전트가 재로그인 |
| Q6 | **autotest_agent는 별도 저장소 유지** (`/Users/kyusik/autotest_agent`). DTO는 엑셀 스펙이 진실의 원천 |

### 신규 DB 스키마 (9 테이블)

| 테이블 | 역할 | 주요 변경 |
|---|---|---|
| AT_USER_INFO | 사용자 + 토큰 | **신규** (USER_ID, USER_KEY CHAR(8), AUTH_TOKEN CHAR(6), USE_YN) |
| AT_APP_INFO | 앱 정보 | **신규** (APP_ID, AOS_PACKAGE_NAME, IOS_PACKAGE_NAME) |
| AT_DEVICE_INFO | 기기 | OS_TYPE(0:android,1:iOS), DEVICE_TYPE(0:폰,1:태블릿), ONEUI_VERSION 컬럼 추가 |
| AT_LOCATOR_INFO | 로케이터 | **신규** (LOCATOR_ID, APP_ID, LOCATOR_TYPE(0:ID,1:XPATH), AOS_VALUE, IOS_VALUE) |
| AT_SC_INFO | 시나리오 | App 직속, OS_TYPE + APP_ACTIVITY 컬럼 |
| AT_JOB_INFO | Job | 거의 동일 |
| AT_STEP_INFO | Step | **STEP_TARGET → LOCATOR_ID FK**, STEP_TYPE 4종(TAP/INPUT/MANUAL/CHECK) |
| AT_PLAN_GROUP | 실행 묶음 | **신규** (PLAN_GROUP_ID, PLAN_COUNT) |
| AT_PLAN_STATUS | 실행 상태+결과 | **신규** (PLAN_STATUS init/testing/done, PLAN_RESULT S/F, FAIL_LAST_STEP) |

### 제어서버 5 API (모두 POST)

1. `/Login` — 에이전트 로그인, USER_KEY 검증 후 AUTH_TOKEN 발급 + deviceList + appList 반환
2. `/getLocators` — 앱별 로케이터 일괄 조회 (앱당 1회, 에이전트가 캐시)
3. `/fetchNextScenario` — 폴링, init 상태 plan 1건 pop (planGroupID + planID + Job + appLaunch 반환)
4. `/startTestPlan` — init → testing 전이 (기기 점유)
5. `/endTestPlan` — testing → done (success Y/N, lastStep, description 기록)

에러코드: 1xxx(인증), 2xxx(로케이터), 3xxx(테스트잡), 4xxx(테스트제어), 9999(내부)

### 아키텍처

```
[웹 UI] → [관리서버 9109] ←(같은 DB)→ [제어서버 9119: 5 API]
                                            ↑ polling
                                      [autotest_agent (별도 저장소)]
                                            ↓
                                      [Appium + 실기기]
```

---

## Phase 계획

### Phase 1: DB 스키마 재정의 (H2 Oracle 모드) — 3~4일
- `common/entity/` 9개 엔티티 재설계: User/App/Device/Locator/Scenario/Job/Step/PlanGroup/PlanStatus
- `common/repository/` 9개 리포지토리
- 기존 엔티티 5개 삭제: Suite, TestResult, StepResult, ExecLog + 관련 리포지토리
- `V1__init_schema.sql` 재작성 (이전 파일 아카이브 후 덮어쓰기) — Oracle 호환 DDL (VARCHAR2, SEQUENCE, DATE)
- `application.yml` dev profile: H2 MODE=Oracle, prod profile: oracle thin driver
- JPA dialect: `org.hibernate.dialect.OracleDialect`

### Phase 2: 제어서버 5 API + 인증 — 3일
- `script-control/controller/`: AuthController, AppController, PlanController (5 endpoint)
- `script-control/service/`: AuthService (토큰 발급), LocatorService, PlanQueueService, PlanStatusService
- `AuthInterceptor`: authToken 헤더/바디 검증 → 1001 에러
- ErrorCode enum 13종 + GlobalExceptionHandler 통합
- 기존 `AppiumService`, `ExecutionService`, `ExecutionController`, `DeviceController` **삭제**

### Phase 3: 관리 웹 UI 재구성 — 4~5일
- `script-management/static/index.html` 재작성:
  - 삭제: Suite 관리, Test Result 상세
  - 신규: 사용자/토큰 발급, 앱 등록(AOS+iOS 동시), **로케이터 관리**(AOS/iOS 매핑 표), 플랜 그룹 생성, 실행 현황
- Step 편집 UI: target 자유 입력 → **로케이터 드롭다운** 교체
- `script-management/controller/`: User/App/Locator/Scenario/Job/Step/PlanGroup CRUD 추가, 기존 Suite/Result 삭제

### Phase 4: autotest_agent 연동 (별도 저장소) — 3일
- `/Users/kyusik/autotest_agent`의 `ControlServerService` 인터페이스를 v0.5 5 API에 매핑
- 기존 메서드 시그니처 변경: `fetchNextJob` → `fetchNextScenario` (응답 DTO 재정의)
- 신규 메서드: `agentLogin`, `getLocators`, `startTestPlan`, `endTestPlan`
- Locator 캐시: 앱 최초 로그인 후 `getLocators` 1회 → in-memory Map, Step 실행 시 `locatorId + platform → (aosValue|iosValue)` 변환
- Manual step: STEP_TYPE=MANUAL 시 INPUT_VALUE(ms) 만큼 `delay`

### Phase 5: 시나리오 마이그레이션 + E2E 검증 — 2일
- `scripts/register-*.sh` 재작성: App 등록 → Locator 9개 (KEYPAD_NUM_0 등) → Scenario/Job/Step
- 현금영수증 1,004원 시나리오 E2E:
  1. 웹UI에서 PlanGroup 생성 (시나리오 포함)
  2. autotest_agent 폴링 → fetchNextScenario 수신
  3. startTestPlan → Appium 실행 → endTestPlan (success=Y)
  4. AT_PLAN_STATUS 상태 전이 + 결과 확인
- `appium-tests` 모듈 재구성 (v0.5 API 호출 통합 테스트)

**총 예상 일수: 15~17일**

### 위험 요소
- 🔴 H2 Oracle 모드 ↔ 실제 Oracle 호환성 차이 (CHAR 공백 패딩, 시퀀스 동작 등)
- 🔴 Phase 1~3 기존 코드 70%+ 폐기 → 시나리오 등록 DB 데이터도 모두 재생성 필요
- 🟡 v0.5 스펙 vs PPT ver 1.4 기획서 충돌 (Step 결과 상세, 스크린샷, 통계)
- 🟡 autotest_agent DTO 변환 (기존 Scenario 2계층 → 신규 planGroup/plan/Job/Step 구조)

---

## 이전 계획 (아카이브, 2026-03-27 기준)

### 상태: Phase 1~3 완료, Phase 4~6 미착수

### 완료된 작업

#### Phase 1: PostgreSQL DB 연동 + 스키마 (완료)
- `server/build.gradle.kts` - JPA, PostgreSQL, Flyway 의존성 추가
- `application.yml` - PostgreSQL + HikariCP 설정 (PPT 스펙 준수)
- `V1__init_schema.sql` - 8개 테이블 + 6개 시퀀스 + 9개 인덱스
- JPA 엔티티 8개 (SuiteEntity ~ ExecLogEntity)
- Repository 8개 (SuiteRepository ~ ExecLogRepository)
- `IdGenerator` - SU000001 포맷 시퀀스 기반 ID 생성
- ScriptService - ConcurrentHashMap → JPA Repository 전환
- ExecutionService - DB 저장 + AT_STEP_RESULT 기록

#### Phase 2: 사용자/생성자 추적 (완료)
- 모든 DTO에 createdBy/updatedBy/executedBy 필드 추가
- 모든 모델에 생성자/수정자 필드 추가
- StepType enum (ACTION/ASSERT/MANUAL), TestStatus에 WAITING_MANUAL 추가

#### Phase 3: 서버 분리 (완료)
- `settings.gradle.kts` - common, script-management, script-control, appium-tests
- `common/` - 공유 라이브러리 (entity, repository, dto, model, util, service)
- `script-management/` - 스크립트 관리 서버 (port 9109, Flyway 실행)
- `script-control/` - 스크립트 제어 서버 (port 9119)
- 웹 UI에서 execution API는 CONTROL_API(9119) 호출
- 실행 스크립트: start-management.sh, start-control.sh, start-all.sh

#### Phase 3.5: 시나리오 확장 + 문서화 (완료)
- 결제 시나리오 4개: 리더기(1K), 리더기(54K 서명), 현금영수증(1K), 카메라결제(1K)
- 영수증 시나리오 2개: SMS 재발행, 이메일 재발행
- 현금영수증 고객구분번호 수동 입력(8초 대기)으로 변경
- 개발 현황 문서 작성: `docs/development-status.md`
- GitHub 레포 등록: ksbae901214/appium (private)

### 풀테스트 결과: 19/19 PASS (2026-03-27)
- 서버 기동, Flyway, Suite CRUD, Scenario/Job/Step 계층, CASCADE DELETE 등 전항목 통과

> ⚠️ 이 계획은 2026-04-22 v0.5 스펙 정렬로 폐기됨. 참고용으로만 보존.
