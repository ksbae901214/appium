# Task 009: ExecutionService DB 연동 리팩토링

- **Phase**: 1-7
- **Status**: pending
- **Priority**: critical
- **Depends on**: 005, 006, 007, 008
- **Blocks**: 010

## 목표

ExecutionService의 인메모리 결과 저장소를 DB로 교체하고,
Step별 실행 상세를 AT_STEP_RESULT에 기록한다.

## 변경 대상

### 파일: `server/src/main/kotlin/com/example/appium/service/ExecutionService.kt`

### 제거

```kotlin
// 제거
private val results = ConcurrentHashMap<String, TestResult>()
```

### 주입

```kotlin
@Service
class ExecutionService(
    private val scriptService: ScriptService,
    private val appiumService: AppiumService,
    private val testResultRepository: TestResultRepository,
    private val stepResultRepository: StepResultRepository,
    private val execLogRepository: ExecLogRepository,
    private val idGenerator: IdGenerator
)
```

### 메서드 변환

| 기존 메서드 | 변환 내용 |
|-------------|-----------|
| findAllResults() | testResultRepository.findAllByOrderByExecStartTimeDesc() |
| findResultById(id) | testResultRepository.findById(id) |
| findResultsBySuiteId(suiteId) | testResultRepository.findBySuId(suiteId) |
| execute(request) | Entity 생성 → save → 비동기 실행 시작 |
| stopExecution(resultId) | Entity 조회 → 상태 변경 → save |
| executeWithAppium(...) | Step 실행마다 StepResultEntity 생성 → save |

### Step별 결과 기록

```kotlin
// 각 step 실행 후
val stepResult = StepResultEntity(
    stepResultId = idGenerator.nextStepResultId(),  // 또는 UUID
    resultId = result.resultId,
    stepId = step.stepId,
    stepStatus = if (success) "S" else "F",
    errorMessage = errorMsg,
    screenshotPath = "",    // Phase 6에서 구현
    durationMs = duration,
    execOrder = orderCounter++
)
stepResultRepository.save(stepResult)
```

### 실행 로그 기록

```kotlin
private fun log(resultId: String, level: String, message: String) {
    execLogRepository.save(ExecLogEntity(
        logId = UUID.randomUUID().toString().take(20),
        resultId = resultId,
        logLevel = level,
        logMessage = message
    ))
}
```

## 주의사항

- 비동기 실행(Thread) 내에서 DB 저장 시 트랜잭션 관리 주의
  - `@Transactional`은 별도 스레드에서 작동하지 않음
  - `TransactionTemplate` 사용 또는 Repository.save()가 자체 트랜잭션 생성
- 실행 중 실시간 업데이트: Step 완료마다 DB에 중간 결과 저장
- `executedBy` 필드를 AT_TEST_RESULT에 기록

## 검증

```bash
# 1. 테스트 실행
curl -X POST .../execution/run \
  -d '{"suiteId":"SU000001","executedBy":"dev@nicevan.co.kr"}'

# 2. 결과 확인
curl .../execution/results

# 3. DB에서 AT_TEST_RESULT 확인
psql -d appium_test -c "SELECT * FROM AT_TEST_RESULT"

# 4. Step별 상세 확인
psql -d appium_test -c "SELECT * FROM AT_STEP_RESULT WHERE RESULT_ID = 'RS000001'"
```
