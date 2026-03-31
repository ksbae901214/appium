# APP 테스트 자동화 서비스 - 구현 계획서

> Spec: `.specify/spec.md` ver 1.4.1
> Last updated: 2026-03-27

---

## 1. 기술 스택

| 계층 | 기술 | 버전 | 비고 |
|------|------|------|------|
| 언어 | Kotlin | 1.9.25 | |
| 프레임워크 | Spring Boot | 3.5.0 | |
| 빌드 | Gradle Kotlin DSL | 멀티모듈 | |
| DB | PostgreSQL | 16 | HikariCP 풀링 |
| ORM | Spring Data JPA | Hibernate | |
| 마이그레이션 | Flyway | | SQL 기반 |
| JDK | OpenJDK | 17 | |
| 테스트 | JUnit 5 | | Appium Java Client 9.3.0 |
| 실시간 | SSE | | Server-Sent Events |

---

## 2. 프로젝트 구조 (목표)

```
appium/
├── common/                          # 공통 모듈 (라이브러리)
│   ├── build.gradle.kts
│   └── src/main/kotlin/com/example/appium/common/
│       ├── entity/
│       │   ├── SuiteEntity.kt       # AT_SU_INFO
│       │   ├── ScenarioEntity.kt    # AT_SC_INFO
│       │   ├── JobEntity.kt         # AT_JOB_INFO
│       │   ├── StepEntity.kt        # AT_STEP
│       │   ├── TestResultEntity.kt  # AT_TEST_RESULT
│       │   ├── StepResultEntity.kt  # AT_STEP_RESULT
│       │   ├── DeviceEntity.kt      # AT_DEVICE_INFO
│       │   └── ExecLogEntity.kt     # AT_EXEC_LOG
│       ├── repository/
│       │   ├── SuiteRepository.kt
│       │   ├── ScenarioRepository.kt
│       │   ├── JobRepository.kt
│       │   ├── StepRepository.kt
│       │   ├── TestResultRepository.kt
│       │   ├── StepResultRepository.kt
│       │   ├── DeviceRepository.kt
│       │   └── ExecLogRepository.kt
│       ├── model/
│       │   └── Enums.kt             # Platform, TestStatus, ActionType 등
│       ├── dto/
│       │   ├── ScriptRequest.kt
│       │   ├── ScriptResponse.kt
│       │   ├── ExecutionRequest.kt
│       │   ├── ExecutionResponse.kt
│       │   ├── DeviceRequest.kt
│       │   ├── DeviceResponse.kt
│       │   └── ErrorResponse.kt
│       └── util/
│           └── IdGenerator.kt       # SU000001 포맷 ID 생성
│
├── script-management/               # 스크립트 관리 서버 (port 9109)
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/com/example/appium/management/
│       │   ├── ManagementApplication.kt
│       │   ├── config/
│       │   │   ├── CorsConfig.kt
│       │   │   └── GlobalExceptionHandler.kt
│       │   ├── controller/
│       │   │   ├── HealthController.kt
│       │   │   ├── ScriptController.kt
│       │   │   ├── ResultController.kt
│       │   │   └── StatsController.kt
│       │   └── service/
│       │       ├── ScriptService.kt
│       │       ├── ResultQueryService.kt
│       │       └── StatsService.kt
│       └── resources/
│           ├── application.yml
│           └── static/
│               └── index.html
│
├── script-control/                  # 스크립트 제어 서버 (port 9119)
│   ├── build.gradle.kts
│   └── src/main/
│       ├── kotlin/com/example/appium/control/
│       │   ├── ControlApplication.kt
│       │   ├── config/
│       │   │   ├── CorsConfig.kt
│       │   │   └── GlobalExceptionHandler.kt
│       │   ├── controller/
│       │   │   ├── HealthController.kt
│       │   │   ├── ExecutionController.kt
│       │   │   └── DeviceController.kt
│       │   └── service/
│       │       ├── ExecutionService.kt
│       │       ├── AppiumService.kt
│       │       ├── DeviceService.kt
│       │       └── ScreenshotService.kt
│       └── resources/
│           └── application.yml
│
├── appium-tests/                    # E2E 테스트 (기존)
│
├── scripts/                         # 실행 스크립트
│   ├── start-management.sh
│   ├── start-control.sh
│   └── start-all.sh
│
├── build.gradle.kts                 # 루트 빌드 파일
├── settings.gradle.kts              # 모듈 등록
└── .specify/
    ├── spec.md
    └── plan.md                      # 이 문서
```

---

## 3. 구현 Phase

### Phase 1: DB 연동 + 스키마 (단일 서버에서 먼저 검증)

기존 `server/` 모듈에 PostgreSQL + JPA를 연동하여 인메모리 저장소를 DB로 교체한다.
서버 분리(Phase 3) 전에 단일 서버에서 DB 연동이 정상 동작하는지 먼저 검증한다.

#### 1-1. 의존성 추가

**파일**: `server/build.gradle.kts`

```kotlin
// 추가할 의존성
implementation("org.springframework.boot:spring-boot-starter-data-jpa")
implementation("org.flywaydb:flyway-core")
implementation("org.flywaydb:flyway-database-postgresql")
runtimeOnly("org.postgresql:postgresql")
```

#### 1-2. DB 설정

**파일**: `server/src/main/resources/application.yml`

```yaml
server:
  port: 9090

spring:
  application:
    name: appium-local-server
  jackson:
    default-property-inclusion: non_null
  datasource:
    url: jdbc:postgresql://localhost:5432/appium_test
    username: ${DB_USERNAME:kyusik}
    password: ${DB_PASSWORD:}
    hikari:
      maximum-pool-size: 25
      minimum-idle: 10
      connection-timeout: 5000
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
  flyway:
    enabled: true
    locations: classpath:db/migration
```

#### 1-3. Flyway 마이그레이션

**파일**: `server/src/main/resources/db/migration/V1__init_schema.sql`

8개 테이블 + 6개 시퀀스 + 9개 인덱스 생성.
spec.md 섹션 4의 스키마 정의를 그대로 SQL로 변환.

```sql
-- 테이블
CREATE TABLE AT_SU_INFO ( ... );
CREATE TABLE AT_SC_INFO ( ... );
CREATE TABLE AT_JOB_INFO ( ... );
CREATE TABLE AT_STEP ( ... );
CREATE TABLE AT_TEST_RESULT ( ... );
CREATE TABLE AT_STEP_RESULT ( ... );
CREATE TABLE AT_DEVICE_INFO ( ... );
CREATE TABLE AT_EXEC_LOG ( ... );

-- 시퀀스
CREATE SEQUENCE SEQ_SU START 1;
CREATE SEQUENCE SEQ_SC START 1;
CREATE SEQUENCE SEQ_JB START 1;
CREATE SEQUENCE SEQ_ST START 1;
CREATE SEQUENCE SEQ_RESULT START 1;
CREATE SEQUENCE SEQ_DEVICE START 1;

-- 인덱스
CREATE INDEX IDX_SC_SU_ID ON AT_SC_INFO(SU_ID);
CREATE INDEX IDX_JOB_SC_ID ON AT_JOB_INFO(SC_ID);
CREATE INDEX IDX_STEP_JOB_ID ON AT_STEP(JOB_ID);
CREATE INDEX IDX_RESULT_SU_ID ON AT_TEST_RESULT(SU_ID);
CREATE INDEX IDX_RESULT_SC_ID ON AT_TEST_RESULT(SC_ID);
CREATE INDEX IDX_RESULT_EXEC_DATE ON AT_TEST_RESULT(EXEC_DATE);
CREATE INDEX IDX_STEP_RESULT_RESULT_ID ON AT_STEP_RESULT(RESULT_ID);
CREATE INDEX IDX_EXEC_LOG_RESULT_ID ON AT_EXEC_LOG(RESULT_ID);
CREATE INDEX IDX_DEVICE_STATUS ON AT_DEVICE_INFO(STATUS);
```

#### 1-4. JPA 엔티티

**패키지**: `com.example.appium.entity`

각 엔티티는 DB 테이블과 1:1 매핑. `@Table(name = "AT_SU_INFO")` 형태.
ID는 String 타입, `@Id` + `@Column(name = "SU_ID")`.
JPA 엔티티는 가변(var)이지만, 서비스 계층에서 모델로 변환 시 불변(val) data class 사용.

엔티티 간 관계:
```
SuiteEntity
  @OneToMany → ScenarioEntity (SU_ID)
    @OneToMany → JobEntity (SC_ID)
      @OneToMany → StepEntity (JOB_ID)

TestResultEntity
  @OneToMany → StepResultEntity (RESULT_ID)
  @OneToMany → ExecLogEntity (RESULT_ID)

DeviceEntity (독립)
```

#### 1-5. Repository

**패키지**: `com.example.appium.repository`

```kotlin
interface SuiteRepository : JpaRepository<SuiteEntity, String> {
    fun findAllByOrderByCreatedAtDesc(): List<SuiteEntity>
}

interface ScenarioRepository : JpaRepository<ScenarioEntity, String> {
    fun findBySuIdOrderBySortOrder(suId: String): List<ScenarioEntity>
}

interface JobRepository : JpaRepository<JobEntity, String> {
    fun findByScIdOrderBySortOrder(scId: String): List<JobEntity>
}

interface StepRepository : JpaRepository<StepEntity, String> {
    fun findByJobIdOrderBySortOrder(jobId: String): List<StepEntity>
}

interface TestResultRepository : JpaRepository<TestResultEntity, String> {
    fun findAllByOrderByExecStartTimeDesc(): List<TestResultEntity>
    fun findBySuId(suId: String): List<TestResultEntity>
}

interface StepResultRepository : JpaRepository<StepResultEntity, String> {
    fun findByResultIdOrderByExecOrder(resultId: String): List<StepResultEntity>
}

interface DeviceRepository : JpaRepository<DeviceEntity, String> {
    fun findByStatus(status: String): List<DeviceEntity>
}

interface ExecLogRepository : JpaRepository<ExecLogEntity, String> {
    fun findByResultIdOrderByCreatedAt(resultId: String): List<ExecLogEntity>
}
```

#### 1-6. ID 생성

**파일**: `com.example.appium.util.IdGenerator`

```kotlin
@Component
class IdGenerator(private val jdbcTemplate: JdbcTemplate) {

    fun nextSuiteId(): String = format("SU", "SEQ_SU")
    fun nextScenarioId(): String = format("SC", "SEQ_SC")
    fun nextJobId(): String = format("JB", "SEQ_JB")
    fun nextStepId(): String = format("ST", "SEQ_ST")
    fun nextResultId(): String = format("RS", "SEQ_RESULT")
    fun nextDeviceId(): String = format("DV", "SEQ_DEVICE")

    private fun format(prefix: String, seqName: String): String {
        val nextVal = jdbcTemplate.queryForObject(
            "SELECT nextval('$seqName')", Long::class.java
        ) ?: 1L
        return "$prefix${nextVal.toString().padStart(6, '0')}"
    }
}
```

#### 1-7. Service 리팩토링

**ScriptService 변경 요약**:
- `ConcurrentHashMap<String, TestSuite>` 제거
- Repository 주입 (SuiteRepository, ScenarioRepository, JobRepository, StepRepository)
- IdGenerator 주입
- 각 CRUD 메서드: Entity ↔ Model 변환 + Repository 호출
- `createdBy` / `updatedBy` 파라미터 추가

**ExecutionService 변경 요약**:
- `ConcurrentHashMap<String, TestResult>` 제거
- TestResultRepository, StepResultRepository 주입
- 실행 결과를 DB에 저장
- Step별 실행 결과를 AT_STEP_RESULT에 기록

**SampleDataInitializer 처리**:
- 삭제하거나 프로필 조건부로 변경 (`@Profile("sample")`)
- DB에 이미 데이터가 있으면 skip

---

### Phase 2: 사용자/생성자 추적

Phase 1과 동시 진행. 모든 생성/수정 API에 사용자 정보를 포함한다.

#### 2-1. DTO 변경

**ScriptRequest.kt** - 모든 Create/Update DTO에 추가:
```kotlin
data class CreateTestSuiteRequest(
    val name: String,
    val description: String = "",
    val appPackage: String = "",
    val appActivity: String = "",
    val bundleId: String = "",
    val platform: Platform = Platform.IOS,
    val createdBy: String          // 추가
)
```

**ExecutionRequest** 에 추가:
```kotlin
data class ExecuteRequest(
    val suiteId: String,
    val scenarioId: String? = null,
    val deviceName: String = "",
    val osVersion: String = "",
    val platform: String = "IOS",
    val executedBy: String          // 추가
)
```

#### 2-2. Model 변경

**TestModels.kt** - 모든 모델에 `createdBy`, `updatedBy` 필드 추가.
Step에 `StepType` enum 추가:
```kotlin
enum class StepType { ACTION, ASSERT, MANUAL }
```

---

### Phase 3: 서버 분리

DB 연동이 안정화된 후, 기존 `server/` 모듈을 3개 모듈로 분리한다.

#### 3-1. settings.gradle.kts

```kotlin
rootProject.name = "appium-local"

include("common")
include("script-management")
include("script-control")
include("appium-tests")
```

기존 `server/` 모듈은 제거하거나 `script-management`로 이름 변경.

#### 3-2. common/build.gradle.kts

```kotlin
plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    kotlin("plugin.jpa")
    id("io.spring.dependency-management")
}

// Spring Boot 플러그인 적용하지 않음 (라이브러리 모듈)
// bootJar 비활성, jar 활성

dependencies {
    api("org.springframework.boot:spring-boot-starter-data-jpa")
    api("org.springframework.boot:spring-boot-starter-validation")
    api("com.fasterxml.jackson.module:jackson-module-kotlin")
    runtimeOnly("org.postgresql:postgresql")
}
```

#### 3-3. script-management/build.gradle.kts

```kotlin
plugins {
    kotlin("jvm")
    kotlin("plugin.spring")
    id("org.springframework.boot")
    id("io.spring.dependency-management")
}

dependencies {
    implementation(project(":common"))
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.flywaydb:flyway-core")
    implementation("org.flywaydb:flyway-database-postgresql")
}
```

`application.yml`:
```yaml
server:
  port: 9109
```

#### 3-4. script-control/build.gradle.kts

```kotlin
dependencies {
    implementation(project(":common"))
    implementation("org.springframework.boot:spring-boot-starter-web")
}
```

`application.yml`:
```yaml
server:
  port: 9119
```

#### 3-5. 코드 이관 매핑

| 기존 (server/) | 이관 대상 | 비고 |
|----------------|-----------|------|
| entity/ | common | |
| repository/ | common | |
| model/ | common | |
| dto/ | common | |
| util/IdGenerator | common | |
| config/CorsConfig | management + control | 양쪽 복사 |
| config/GlobalExceptionHandler | management + control | 양쪽 복사 |
| controller/ScriptController | management | |
| controller/HealthController | management + control | 양쪽 복사 |
| controller/ExecutionController | control | |
| controller/DeviceController | control | |
| service/ScriptService | management | |
| service/ExecutionService | control | |
| service/AppiumService | control | |
| resources/static/index.html | management | |
| resources/db/migration/ | management | Flyway는 관리서버에서만 실행 |

#### 3-6. 실행 스크립트

**scripts/start-management.sh**:
```bash
./gradlew :script-management:bootRun
```

**scripts/start-control.sh**:
```bash
./gradlew :script-control:bootRun
```

**scripts/start-all.sh**:
```bash
./gradlew :script-management:bootRun &
./gradlew :script-control:bootRun &
wait
```

---

### Phase 4: Manual Step 지원

#### 4-1. 실행 엔진 변경

`ExecutionService.executeWithAppium()` 내에서 step 타입 분기:

```kotlin
when (step.stepType) {
    StepType.ACTION -> executeAction(step)
    StepType.ASSERT -> executeAssert(step)
    StepType.MANUAL -> waitForManualCompletion(resultId, step)
}
```

#### 4-2. Manual 대기 메커니즘

- manual step 도달 시 `TestResult.status`를 `WAITING_MANUAL`로 변경
- SSE로 클라이언트에 "manual 대기 중" 이벤트 전송
- `/api/v1/execution/manual-complete/{resultId}` POST 호출 시 진행 재개
- 기본 타임아웃 300초 → 초과 시 FAILED 처리
- `CountDownLatch` 또는 `CompletableFuture`로 스레드 대기 구현

#### 4-3. 웹 UI

- 실행 화면에서 "수동 확인 완료" 버튼 표시 (WAITING_MANUAL 상태일 때)
- 남은 타임아웃 시간 카운트다운 표시

---

### Phase 5: Android 지원

#### 5-1. AppiumService 확장

```kotlin
fun createSession(suite: TestSuite, device: DeviceEntity): String? {
    return when (suite.platform) {
        Platform.IOS -> createIosSession(suite, device)
        Platform.ANDROID -> createAndroidSession(suite, device)
    }
}

private fun createAndroidSession(suite: TestSuite, device: DeviceEntity): String? {
    val capsJson = """
    {
        "capabilities": {
            "firstMatch": [{
                "platformName": "Android",
                "appium:automationName": "UiAutomator2",
                "appium:appPackage": "${suite.appPackage}",
                "appium:appActivity": "${suite.appActivity}",
                "appium:udid": "${device.udid}",
                "appium:deviceName": "${device.deviceName}",
                "appium:noReset": true
            }]
        }
    }
    """
    // ...
}
```

#### 5-2. 요소 탐색 전략 분리

```kotlin
private fun findElement(sessionId: String, target: String, platform: Platform): String? {
    val strategies = when (platform) {
        Platform.IOS -> listOf(
            "accessibility id" to target,
            "-ios class chain" to "**/XCUIElementTypeButton[`@name == '$target'`]"
        )
        Platform.ANDROID -> listOf(
            "accessibility id" to target,
            "-android uiautomator" to "new UiSelector().description(\"$target\")"
        )
    }
    // ...
}
```

---

### Phase 6: 추가 기능 (후속)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| 기기 관리 API | AT_DEVICE_INFO CRUD + 상태 관리 | 높음 |
| 스크린샷 캡처 | Appium screenshot API → 파일 저장 → AT_STEP_RESULT.SCREENSHOT_PATH | 높음 |
| 실행 통계 대시보드 | 일별/주별 집계 쿼리 + 차트 UI | 중간 |
| 스크립트 복제 | Suite/Scenario 단위 deep copy | 중간 |
| Step 템플릿 | 자주 쓰는 패턴 저장/불러오기 | 중간 |
| 부분 실행 | 특정 Job/Step부터 시작 | 중간 |
| 결과 내보내기 | Excel (Apache POI) / PDF 생성 | 낮음 |
| 실행 스케줄링 | Spring @Scheduled 또는 Quartz | 낮음 |
| 사용자 인증 | Spring Security + 세션 기반 | 낮음 |

---

## 4. 기존 코드 → 신규 코드 변환 맵

### 4-1. 삭제 대상

| 파일 | 이유 |
|------|------|
| `server/src/.../config/SampleDataInitializer.kt` | DB 마이그레이션 + seed 스크립트로 대체 |

### 4-2. 리팩토링 대상

| 기존 파일 | 변경 내용 |
|-----------|-----------|
| `server/build.gradle.kts` | JPA, PostgreSQL, Flyway 의존성 추가 |
| `server/.../model/TestModels.kt` | createdBy/updatedBy 추가, StepType enum 추가 |
| `server/.../dto/ScriptRequest.kt` | createdBy 필드 추가 |
| `server/.../dto/ScriptResponse.kt` | 생성자/수정자 필드 추가 |
| `server/.../service/ScriptService.kt` | ConcurrentHashMap → Repository |
| `server/.../service/ExecutionService.kt` | ConcurrentHashMap → Repository |
| `server/.../service/AppiumService.kt` | UDID 하드코딩 제거, 플랫폼 분기 |
| `server/.../controller/DeviceController.kt` | 기기 DB 관리 API 추가 |
| `settings.gradle.kts` | 모듈 추가 |

### 4-3. 신규 파일

| 파일 | 용도 |
|------|------|
| `common/` 모듈 전체 | 엔티티, 리포지토리, DTO, 유틸 |
| `script-management/` 모듈 전체 | 스크립트 관리 서버 |
| `script-control/` 모듈 전체 | 스크립트 제어 서버 |
| `db/migration/V1__init_schema.sql` | DB 스키마 |
| `entity/*.kt` (8개) | JPA 엔티티 |
| `repository/*.kt` (8개) | Spring Data JPA Repository |
| `util/IdGenerator.kt` | 포맷 ID 생성 |

---

## 5. 검증 계획

### Phase 1 검증

```bash
# 1. PostgreSQL 실행 확인
pg_isready

# 2. 서버 기동 + Flyway 마이그레이션
./gradlew server:bootRun

# 3. 테이블 생성 확인
psql -d appium_test -c "\dt AT_*"

# 4. API 테스트 - Suite 생성
curl -X POST http://localhost:9090/api/v1/scripts/suites \
  -H "Content-Type: application/json" \
  -d '{"name":"테스트 Suite","platform":"IOS","bundleId":"com.test","createdBy":"dev@nicevan.co.kr"}'

# 5. DB 저장 확인
psql -d appium_test -c "SELECT * FROM AT_SU_INFO"

# 6. ID 포맷 확인 (SU000001)
```

### Phase 2 검증

```bash
# createdBy 필드 포함 생성/수정 API 검증
# 실행 결과에 executedBy 기록 확인
```

### Phase 3 검증

```bash
# 1. 관리서버 기동
./gradlew :script-management:bootRun
# → http://localhost:9109 접속 확인

# 2. 제어서버 기동
./gradlew :script-control:bootRun
# → http://localhost:9119 접속 확인

# 3. 관리서버 API 확인
curl http://localhost:9109/api/v1/scripts/suites

# 4. 제어서버 API 확인
curl -X POST http://localhost:9119/api/v1/execution/run \
  -H "Content-Type: application/json" \
  -d '{"suiteId":"SU000001","executedBy":"dev@nicevan.co.kr"}'

# 5. 기존 E2E 테스트 통과
./gradlew :appium-tests:test
```

---

## 6. 리스크 및 대응

| 리스크 | 영향도 | 대응 |
|--------|--------|------|
| JPA 엔티티 ↔ 기존 모델 불일치 | 높음 | 변환 레이어(mapper) 작성, 기존 API 응답 형식 유지 |
| Flyway 마이그레이션 실패 | 높음 | SQL 문법 사전 검증, 롤백 스크립트 준비 |
| 서버 분리 시 공통 코드 누락 | 중간 | common 모듈에 충분히 추출 후 분리 |
| 기존 인메모리 데이터 유실 | 낮음 | SampleDataInitializer를 seed 마이그레이션(V2)으로 전환 |
| 기존 프론트엔드 API 호환성 | 중간 | 응답 DTO 구조 변경 최소화, 포트 변경 시 CORS 설정 |
