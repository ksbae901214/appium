# Task 015: Manual Step 타입 구현

- **Phase**: 4
- **Status**: pending
- **Priority**: medium
- **Depends on**: 014
- **Blocks**: -

## 목표

Step 종류에 `manual` 타입을 추가하고, 실행 시 사용자 수동 개입 대기 메커니즘을 구현한다.

## 작업 내용

### 1. 실행 엔진 분기

`ExecutionService.executeWithAppium()` 내에서 step.stepType에 따라 분기:

```kotlin
when (step.stepType) {
    "action" -> appiumService.executeAction(action)
    "assert" -> appiumService.executeAssert(assert)
    "manual" -> waitForManualCompletion(resultId, step)
}
```

### 2. Manual 대기 메커니즘

```kotlin
private val manualCompletionLatches = ConcurrentHashMap<String, CountDownLatch>()

private fun waitForManualCompletion(resultId: String, step: StepEntity): Boolean {
    // 상태를 WAITING_MANUAL로 변경
    updateResultStatus(resultId, "WAITING_MANUAL")

    // 대기 (기본 300초 타임아웃)
    val latch = CountDownLatch(1)
    manualCompletionLatches[resultId] = latch

    val completed = latch.await(300, TimeUnit.SECONDS)
    manualCompletionLatches.remove(resultId)

    return completed
}

fun completeManualStep(resultId: String): Boolean {
    val latch = manualCompletionLatches[resultId] ?: return false
    latch.countDown()
    return true
}
```

### 3. API 엔드포인트

`ExecutionController`에 추가:
```kotlin
@PostMapping("/manual-complete/{resultId}")
fun completeManualStep(@PathVariable resultId: String): ResponseEntity<Any>
```

### 4. 웹 UI

실행 화면에서 WAITING_MANUAL 상태일 때:
- "수동 확인 완료" 버튼 표시
- 남은 타임아웃 카운트다운 표시

## 검증

- manual step에서 대기 상태 진입 확인
- API 호출로 수동 완료 시 다음 step 진행 확인
- 타임아웃 초과 시 FAILED 처리 확인
