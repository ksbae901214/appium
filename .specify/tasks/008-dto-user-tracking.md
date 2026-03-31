# Task 008: DTO/Model에 사용자 추적 필드 추가

- **Phase**: 2
- **Status**: pending
- **Priority**: high
- **Depends on**: 001
- **Blocks**: 007, 009

## 목표

모든 생성/수정 요청 DTO에 `createdBy`/`updatedBy` 필드를 추가하고,
응답 모델에도 생성자/수정자 정보를 포함한다.

## 작업 내용

### 파일 1: `server/src/main/kotlin/com/example/appium/dto/ScriptRequest.kt`

변경할 DTO:

```kotlin
data class CreateTestSuiteRequest(
    val name: String,
    val description: String = "",
    val appPackage: String = "",
    val appActivity: String = "",
    val bundleId: String = "",
    val platform: Platform = Platform.IOS,
    val createdBy: String               // 추가: 필수
)

data class UpdateTestSuiteRequest(
    val name: String? = null,
    val description: String? = null,
    val appPackage: String? = null,
    val appActivity: String? = null,
    val bundleId: String? = null,
    val platform: Platform? = null,
    val updatedBy: String? = null       // 추가
)

data class CreateScenarioRequest(
    val name: String,
    val description: String = "",
    val platform: Platform = Platform.IOS,
    val createdBy: String               // 추가
)

data class CreateJobRequest(
    val name: String,
    val createdBy: String               // 추가
)

data class CreateStepRequest(
    val name: String,
    val actions: List<ActionRequest> = emptyList(),
    val asserts: List<AssertRequest> = emptyList(),
    val createdBy: String               // 추가
)
```

### 파일 2: `server/src/main/kotlin/com/example/appium/dto/ScriptResponse.kt`

ExecuteRequest 변경:
```kotlin
data class ExecuteRequest(
    val suiteId: String,
    val scenarioId: String? = null,
    val deviceName: String = "",
    val osVersion: String = "",
    val platform: String = "IOS",
    val executedBy: String              // 추가
)
```

### 파일 3: `server/src/main/kotlin/com/example/appium/model/TestModels.kt`

모든 모델에 추적 필드 추가:
```kotlin
data class TestSuite(
    // ... 기존 필드 ...
    val createdBy: String = "",         // 추가
    val updatedBy: String? = null       // 추가
)

// TestScenario, TestJob, TestStep, TestResult 동일하게 추가
```

StepType enum 추가:
```kotlin
enum class StepType { ACTION, ASSERT, MANUAL }
```

TestStatus에 WAITING_MANUAL 추가:
```kotlin
enum class TestStatus { PENDING, RUNNING, PASSED, FAILED, ERROR, STOPPED, WAITING_MANUAL }
```

## 검증

```bash
./gradlew server:compileKotlin
# 컴파일 성공

# createdBy 누락 시 400 Bad Request 반환 확인
curl -X POST .../suites -d '{"name":"test"}'
# → 400 (createdBy missing)

curl -X POST .../suites -d '{"name":"test","createdBy":"dev@nicevan.co.kr"}'
# → 201 (성공)
```
